package org.example.ems.Service;

import io.jsonwebtoken.Claims;
import org.example.ems.DTO.AuthResponseDTO;
import org.example.ems.DTO.AuthUserDTO;
import org.example.ems.Entity.RefreshToken;
import org.example.ems.Entity.UserAccount;
import org.example.ems.Exception.AuthException;
import org.example.ems.Repository.RefreshTokenRepository;
import org.example.ems.Repository.UserAccountRepository;
import org.example.ems.Security.AppPrincipal;
import org.example.ems.Security.JwtTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class AuthService {
    public static final long REFRESH_DAYS = 14;
    private final UserAccountRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokens;
    private final boolean cookieSecure;
    public AuthService(UserAccountRepository users, RefreshTokenRepository refreshTokens, PasswordEncoder passwordEncoder,
                       JwtTokenService tokens, @Value("${security.refresh-cookie-secure:${AUTH_COOKIE_SECURE:true}}") boolean cookieSecure) {
        this.users = users; this.refreshTokens = refreshTokens; this.passwordEncoder = passwordEncoder; this.tokens = tokens; this.cookieSecure = cookieSecure;
    }

    @Transactional
    public Session login(String email, String password) {
        UserAccount user = users.findByEmailIgnoreCase(email.trim()).orElseThrow(() -> new AuthException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect."));
        if (!user.isEnabled() || user.isAccountLocked()) throw new AuthException(HttpStatus.FORBIDDEN, "This account is disabled. Contact your administrator.");
        if (!passwordEncoder.matches(password, user.getPasswordHash())) throw new AuthException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
        return issueSession(user);
    }

    @Transactional
    public Session refresh(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) throw new AuthException(HttpStatus.UNAUTHORIZED, "Refresh session is missing or expired.");
        RefreshToken current = refreshTokens.findByTokenHash(tokens.secureHash("refresh", rawToken))
                .orElseThrow(() -> new AuthException(HttpStatus.UNAUTHORIZED, "Refresh session is missing or expired."));
        if (current.isRevoked() || current.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new AuthException(HttpStatus.UNAUTHORIZED, "Refresh session is missing or expired.");
        UserAccount user = current.getUser();
        if (!user.isEnabled() || user.isAccountLocked()) {
            current.setRevoked(true);
            return null;
        }
        current.setRevoked(true);
        return issueSession(user);
    }

    @Transactional
    public void logout(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return;
        refreshTokens.findByTokenHash(tokens.secureHash("refresh", rawToken)).ifPresent(token -> {
            token.setRevoked(true);
            UserAccount user = token.getUser(); user.setTokenVersion(user.getTokenVersion() + 1);
            refreshTokens.revokeAllForUser(user.getId());
        });
    }

    @Transactional(readOnly = true)
    public AuthUserDTO currentUser(AppPrincipal principal) {
        UserAccount user = users.findWithEmployeeById(principal.userId()).orElseThrow(() -> new AuthException(HttpStatus.UNAUTHORIZED, "Account is unavailable."));
        return toAuthUser(user);
    }

    @Transactional
    public void changePassword(AppPrincipal principal, String currentPassword, String newPassword) {
        UserAccount user = users.findById(principal.userId()).orElseThrow(() -> new AuthException(HttpStatus.UNAUTHORIZED, "Account is unavailable."));
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) throw new AuthException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        user.setPasswordHash(passwordEncoder.encode(newPassword)); user.setTokenVersion(user.getTokenVersion() + 1);
        refreshTokens.revokeAllForUser(user.getId());
    }

    @Transactional
    public void invalidateUserSessions(UserAccount user) {
        user.setTokenVersion(user.getTokenVersion() + 1);
        refreshTokens.revokeAllForUser(user.getId());
    }

    private Session issueSession(UserAccount user) {
        String refreshValue = tokens.randomOpaqueToken();
        RefreshToken refresh = new RefreshToken(); refresh.setUser(user); refresh.setTokenHash(tokens.secureHash("refresh", refreshValue));
        refresh.setExpiresAt(LocalDateTime.now().plusDays(REFRESH_DAYS)); refresh.setRevoked(false); refreshTokens.save(refresh);
        return new Session(new AuthResponseDTO(tokens.createAccessToken(user), "Bearer", JwtTokenService.ACCESS_SECONDS, toAuthUser(user)), refreshValue);
    }

    public AuthUserDTO toAuthUser(UserAccount user) {
        Long employeeId = user.getEmployee() == null ? null : user.getEmployee().getId();
        String employeeName = user.getEmployee() == null ? null : user.getEmployee().getName();
        Long departmentId = user.getEmployee() == null || user.getEmployee().getDepartment() == null ? null : user.getEmployee().getDepartment().getId();
        String departmentName = user.getEmployee() == null || user.getEmployee().getDepartment() == null ? null : user.getEmployee().getDepartment().getName();
        return new AuthUserDTO(user.getId(), user.getEmail(), user.getRole(), employeeId, employeeName, departmentId, departmentName);
    }
    public boolean isCookieSecure() { return cookieSecure; }
    public record Session(AuthResponseDTO response, String refreshToken) {}
}
