package org.example.ems;

import org.example.ems.Entity.RefreshToken;
import org.example.ems.Entity.UserAccount;
import org.example.ems.Entity.UserRole;
import org.example.ems.Exception.AuthException;
import org.example.ems.Repository.RefreshTokenRepository;
import org.example.ems.Repository.UserAccountRepository;
import org.example.ems.Security.JwtTokenService;
import org.example.ems.Service.AuthService;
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
class AuthServiceTest {
    private static final String JWT_SECRET = "ZmFrZS1zZWNyZXQtZm9yLXRlc3Rpbmctb25seS0zMi1ieXRlcw==";
    @Mock UserAccountRepository users;
    @Mock RefreshTokenRepository refreshTokens;
    private BCryptPasswordEncoder passwords;
    private JwtTokenService jwt;
    private AuthService auth;

    @BeforeEach void setUp() {
        passwords = new BCryptPasswordEncoder(4);
        jwt = new JwtTokenService(JWT_SECRET, "test-reset-hmac-secret-at-least-32-characters-long");
        auth = new AuthService(users, refreshTokens, passwords, jwt, false);
    }

    @Test void successfulLoginReturnsAccessTokenAndIssuesHashedRefreshToken() {
        UserAccount user = user(); user.setPasswordHash(passwords.encode("Strong!Pass9"));
        when(users.findByEmailIgnoreCase("hr@example.com")).thenReturn(Optional.of(user));

        AuthService.Session session = auth.login("hr@example.com", "Strong!Pass9");

        assertEquals("HR_ADMIN", jwt.parseAccessToken(session.response().accessToken()).get("role"));
        assertEquals("hr@example.com", session.response().user().email());
        assertFalse(session.refreshToken().isBlank());
        verify(refreshTokens).save(argThat(token -> !token.getTokenHash().equals(session.refreshToken()) && !token.isRevoked()));
    }

    @Test void invalidPasswordReturnsUnauthorized() {
        UserAccount user = user(); user.setPasswordHash(passwords.encode("Strong!Pass9"));
        when(users.findByEmailIgnoreCase("hr@example.com")).thenReturn(Optional.of(user));
        AuthException exception = assertThrows(AuthException.class, () -> auth.login("hr@example.com", "wrong"));
        assertEquals(401, exception.getStatus().value());
    }

    @Test void disabledAccountCannotLogin() {
        UserAccount user = user(); user.setEnabled(false); user.setPasswordHash(passwords.encode("Strong!Pass9"));
        when(users.findByEmailIgnoreCase("hr@example.com")).thenReturn(Optional.of(user));
        assertEquals(403, assertThrows(AuthException.class, () -> auth.login("hr@example.com", "Strong!Pass9")).getStatus().value());
    }

    @Test void logoutRevokesRefreshAndInvalidatesExistingAccessTokens() {
        UserAccount user = user(); RefreshToken refresh = new RefreshToken(); refresh.setUser(user); refresh.setExpiresAt(LocalDateTime.now().plusDays(1));
        when(refreshTokens.findByTokenHash(jwt.secureHash("refresh", "raw-refresh"))).thenReturn(Optional.of(refresh));
        auth.logout("raw-refresh");
        assertTrue(refresh.isRevoked()); assertEquals(1, user.getTokenVersion());
        verify(refreshTokens).revokeAllForUser(user.getId());
    }

    @Test void malformedJwtIsRejected() { assertThrows(io.jsonwebtoken.JwtException.class, () -> jwt.parseAccessToken("header.payload.invalid")); }

    private UserAccount user() {
        UserAccount user = new UserAccount(); user.setId(17L); user.setEmail("hr@example.com"); user.setRole(UserRole.HR_ADMIN); user.setEnabled(true); return user;
    }
}
