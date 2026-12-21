package org.example.ems;

import org.example.ems.Entity.PasswordResetRequest;
import org.example.ems.Entity.UserAccount;
import org.example.ems.Repository.PasswordResetRequestRepository;
import org.example.ems.Repository.RefreshTokenRepository;
import org.example.ems.Repository.UserAccountRepository;
import org.example.ems.Security.JwtTokenService;
import org.example.ems.Security.PasswordPolicy;
import org.example.ems.Service.PasswordResetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {
    private static final String SECRET = "ZmFrZS1zZWNyZXQtZm9yLXRlc3Rpbmctb25seS0zMi1ieXRlcw==";
    @Mock UserAccountRepository users; @Mock PasswordResetRequestRepository requests; @Mock RefreshTokenRepository refreshTokens;
    @Mock org.springframework.mail.javamail.JavaMailSender mailSender;
    private JwtTokenService tokens; private BCryptPasswordEncoder passwords; private PasswordResetService service;
    @BeforeEach void setUp() { tokens = new JwtTokenService(SECRET, "test-reset-hmac-secret-at-least-32-characters-long"); passwords = new BCryptPasswordEncoder(4); service = new PasswordResetService(users, requests, refreshTokens, mailSender, tokens, new PasswordPolicy(), passwords, "hr@example.com", "smtp.example.com"); }

    @Test void correctOtpCreatesShortLivedSingleUseResetGrant() {
        PasswordResetRequest request = request(); request.setOtpHash(tokens.secureHash("password-otp:request-1", "123456"));
        when(requests.lockByRequestId("request-1")).thenReturn(Optional.of(request));
        var result = service.verifyOtp("request-1", "123456");
        assertEquals(600, result.expiresIn()); assertNotNull(request.getVerifiedAt()); assertNotNull(request.getResetTokenHash());
        assertNotEquals(result.resetToken(), request.getResetTokenHash());
    }

    @Test void verifiedOtpCannotBeUsedAgainToIssueAnotherGrant() {
        PasswordResetRequest request = request(); request.setVerifiedAt(LocalDateTime.now());
        when(requests.lockByRequestId("request-1")).thenReturn(Optional.of(request));
        assertThrows(org.example.ems.Exception.AuthException.class, () -> service.verifyOtp("request-1", "123456"));
    }

    @Test void fifthIncorrectOtpAttemptIsRejectedAndCounted() {
        PasswordResetRequest request = request(); request.setAttempts(4); request.setOtpHash(tokens.secureHash("password-otp:request-1", "123456"));
        when(requests.lockByRequestId("request-1")).thenReturn(Optional.of(request));
        var error = assertThrows(org.example.ems.Exception.AuthException.class, () -> service.verifyOtp("request-1", "999999"));
        assertEquals(429, error.getStatus().value()); assertEquals(5, request.getAttempts());
    }

    @Test void expiredOtpIsConsumed() {
        PasswordResetRequest request = request(); request.setExpiresAt(LocalDateTime.now().minusSeconds(2));
        when(requests.lockByRequestId("request-1")).thenReturn(Optional.of(request));
        assertThrows(org.example.ems.Exception.AuthException.class, () -> service.verifyOtp("request-1", "123456"));
        assertNotNull(request.getConsumedAt());
    }

    @Test void passwordResetChangesBcryptHashAndRevokesRefreshSessions() {
        UserAccount user = new UserAccount(); user.setId(10L); user.setPasswordHash(passwords.encode("Old!Pass9"));
        PasswordResetRequest request = request(); request.setUser(user); request.setVerifiedAt(LocalDateTime.now());
        request.setResetTokenHash(tokens.secureHash("password-reset-grant", "reset-grant")); request.setResetTokenExpiresAt(LocalDateTime.now().plusMinutes(8));
        when(requests.findByResetTokenHash(tokens.secureHash("password-reset-grant", "reset-grant"))).thenReturn(Optional.of(request));
        service.resetPassword("reset-grant", "New!Pass8word", "New!Pass8word");
        assertTrue(passwords.matches("New!Pass8word", user.getPasswordHash())); assertEquals(1, user.getTokenVersion());
        verify(refreshTokens).revokeAllForUser(10L); verify(requests).invalidateAllForUser(eq(10L), any(LocalDateTime.class));
    }

    @Test void forgotPasswordResponseDoesNotSayCodeWasSentWhenMailIsNotAvailable() {
        UserAccount user = new UserAccount(); user.setId(4L); user.setEmail("person@example.com"); user.setEnabled(true);
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        when(requests.findTopByUser_IdAndConsumedAtIsNullOrderByCreatedAtDesc(4L)).thenReturn(Optional.empty());
        when(requests.countByUser_IdAndCreatedAtAfter(eq(4L), any(LocalDateTime.class))).thenReturn(0L);
        when(requests.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(mailSender.createMimeMessage()).thenThrow(new IllegalStateException("offline"));
        var response = service.requestReset("person@example.com");
        assertTrue(response.message().contains("email delivery is available"));
        verify(mailSender).createMimeMessage();
    }

    private PasswordResetRequest request() {
        PasswordResetRequest r = new PasswordResetRequest(); r.setRequestId("request-1"); r.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        r.setOtpHash(tokens.secureHash("password-otp:request-1", "000000")); return r;
    }
}
