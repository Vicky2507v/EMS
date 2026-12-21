package org.example.ems.Service;

import jakarta.mail.internet.MimeMessage;
import org.example.ems.DTO.ResetVerifiedDTO;
import org.example.ems.Entity.PasswordResetRequest;
import org.example.ems.Entity.UserAccount;
import org.example.ems.Exception.AuthException;
import org.example.ems.Repository.PasswordResetRequestRepository;
import org.example.ems.Repository.RefreshTokenRepository;
import org.example.ems.Repository.UserAccountRepository;
import org.example.ems.Security.JwtTokenService;
import org.example.ems.Security.PasswordPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

@Service
public class PasswordResetService {
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final String GENERIC_MESSAGE = "If the address matches an account and email delivery is available, password reset instructions will arrive shortly.";
    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_REQUESTS_PER_HOUR = 3;
    private static final long OTP_MINUTES = 5;
    private final UserAccountRepository users;
    private final PasswordResetRequestRepository requests;
    private final RefreshTokenRepository refreshTokens;
    private final JavaMailSender mailSender;
    private final JwtTokenService tokenService;
    private final PasswordPolicy passwordPolicy;
    private final PasswordEncoder passwordEncoder;
    private final String from;
    private final String mailHost;

    public PasswordResetService(UserAccountRepository users, PasswordResetRequestRepository requests,
                                RefreshTokenRepository refreshTokens, JavaMailSender mailSender,
                                JwtTokenService tokenService, PasswordPolicy passwordPolicy, PasswordEncoder passwordEncoder,
                                @Value("${MAIL_FROM:}") String from, @Value("${spring.mail.host:}") String mailHost) {
        this.users = users; this.requests = requests; this.refreshTokens = refreshTokens; this.mailSender = mailSender;
        this.tokenService = tokenService; this.passwordPolicy = passwordPolicy; this.passwordEncoder = passwordEncoder; this.from = from; this.mailHost = mailHost;
    }

    @Transactional(noRollbackFor = AuthException.class)
    public RequestResult requestReset(String email) {
        String challengeIfUnknown = UUID.randomUUID().toString();
        UserAccount user = users.findByEmailIgnoreCase(email.trim()).orElse(null);
        if (user == null || !user.isEnabled() || user.isAccountLocked()) return new RequestResult(challengeIfUnknown, GENERIC_MESSAGE);
        LocalDateTime now = LocalDateTime.now();
        var latest = requests.findTopByUser_IdAndConsumedAtIsNullOrderByCreatedAtDesc(user.getId());
        if (latest.isPresent() && latest.get().getCreatedAt().isAfter(now.minusSeconds(60)))
            return new RequestResult(latest.get().getRequestId(), GENERIC_MESSAGE);
        if (requests.countByUser_IdAndCreatedAtAfter(user.getId(), now.minusHours(1)) >= MAX_REQUESTS_PER_HOUR)
            return new RequestResult(challengeIfUnknown, GENERIC_MESSAGE);

        requests.invalidateAllForUser(user.getId(), now);
        String otp = tokenService.sixDigitOtp();
        PasswordResetRequest request = new PasswordResetRequest();
        request.setUser(user); request.setRequestId(UUID.randomUUID().toString());
        request.setOtpHash(tokenService.secureHash("password-otp:" + request.getRequestId(), otp));
        request.setExpiresAt(now.plusMinutes(OTP_MINUTES)); requests.saveAndFlush(request);
        try { sendOtp(user.getEmail(), otp); }
        catch (Exception ex) { log.warn("Password reset email delivery failed for user id {}", user.getId(), ex); }
        return new RequestResult(request.getRequestId(), GENERIC_MESSAGE);
    }

    @Transactional(noRollbackFor = AuthException.class)
    public ResetVerifiedDTO verifyOtp(String requestId, String otp) {
        PasswordResetRequest request = requests.lockByRequestId(requestId)
                .orElseThrow(() -> new AuthException(HttpStatus.BAD_REQUEST, "The code is invalid or has expired."));
        LocalDateTime now = LocalDateTime.now();
        if (request.getConsumedAt() != null || request.getVerifiedAt() != null) throw new AuthException(HttpStatus.BAD_REQUEST, "This reset request has already been used.");
        if (request.getExpiresAt().isBefore(now)) {
            request.setConsumedAt(now);
            throw new AuthException(HttpStatus.BAD_REQUEST, "The code has expired. Request a new one.");
        }
        if (request.getAttempts() >= MAX_ATTEMPTS) throw new AuthException(HttpStatus.TOO_MANY_REQUESTS, "Too many incorrect attempts. Request a new code.");
        String candidate = tokenService.secureHash("password-otp:" + requestId, otp);
        if (!MessageDigest.isEqual(request.getOtpHash().getBytes(StandardCharsets.US_ASCII), candidate.getBytes(StandardCharsets.US_ASCII))) {
            request.setAttempts(request.getAttempts() + 1);
            throw new AuthException(request.getAttempts() >= MAX_ATTEMPTS ? HttpStatus.TOO_MANY_REQUESTS : HttpStatus.BAD_REQUEST,
                    request.getAttempts() >= MAX_ATTEMPTS ? "Too many incorrect attempts. Request a new code." : "The code is incorrect.");
        }
        String resetToken = tokenService.randomOpaqueToken();
        request.setVerifiedAt(now); request.setResetTokenHash(tokenService.secureHash("password-reset-grant", resetToken));
        request.setResetTokenExpiresAt(now.plusMinutes(10));
        return new ResetVerifiedDTO(resetToken, 600);
    }

    @Transactional(noRollbackFor = AuthException.class)
    public void resetPassword(String resetToken, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) throw new AuthException(HttpStatus.BAD_REQUEST, "The passwords do not match.");
        passwordPolicy.validate(newPassword);
        PasswordResetRequest request = requests.findByResetTokenHash(tokenService.secureHash("password-reset-grant", resetToken))
                .orElseThrow(() -> new AuthException(HttpStatus.BAD_REQUEST, "Password reset verification is invalid or expired."));
        LocalDateTime now = LocalDateTime.now();
        if (request.getConsumedAt() != null || request.getVerifiedAt() == null || request.getResetTokenExpiresAt() == null || request.getResetTokenExpiresAt().isBefore(now))
            throw new AuthException(HttpStatus.BAD_REQUEST, "Password reset verification is invalid or expired.");
        UserAccount user = request.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setTokenVersion(user.getTokenVersion() + 1);
        refreshTokens.revokeAllForUser(user.getId());
        requests.invalidateAllForUser(user.getId(), now);
    }

    private void sendOtp(String email, String otp) throws Exception {
        if (mailHost.isBlank() || from.isBlank()) throw new IllegalStateException("SMTP email configuration is unavailable.");
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
        helper.setFrom(from); helper.setTo(email); helper.setSubject("Your Orgnexa password reset code");
        helper.setText("<div style='font-family:Arial,sans-serif;color:#243247;max-width:560px;margin:auto'>"
                + "<h2 style='color:#24569b'>Orgnexa</h2><p>Use this six-digit code to reset your password:</p>"
                + "<p style='font-size:30px;letter-spacing:8px;font-weight:700'>" + otp + "</p>"
                + "<p>This code expires in five minutes. Never share it with anyone.</p>"
                + "<p>If you did not request a password reset, you can ignore this email.</p></div>", true);
        mailSender.send(message);
    }
    public record RequestResult(String requestId, String message) {}
}
