package org.example.ems.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.example.ems.DTO.*;
import org.example.ems.Exception.AuthException;
import org.example.ems.Security.AppPrincipal;
import org.example.ems.Service.AuthService;
import org.example.ems.Service.PasswordResetService;
import org.example.ems.Security.PasswordPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import java.util.Arrays;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final String REFRESH_COOKIE = "orgnexa_refresh";
    private final AuthService auth;
    private final PasswordResetService passwordReset;
    private final PasswordPolicy passwordPolicy;
    private final boolean secureCookie;
    private final String[] allowedOrigins;
    public AuthController(AuthService auth, PasswordResetService passwordReset, PasswordPolicy passwordPolicy,
                          @Value("${security.refresh-cookie-secure:${AUTH_COOKIE_SECURE:true}}") boolean secureCookie,
                          @Value("${app.cors.allowed-origins}") String allowedOrigins) {
        this.auth = auth; this.passwordReset = passwordReset; this.passwordPolicy = passwordPolicy;
        this.secureCookie = secureCookie; this.allowedOrigins = Arrays.stream(allowedOrigins.split(",")).map(String::trim).toArray(String[]::new);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        AuthService.Session session = auth.login(request.email(), request.password());
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, refreshCookie(session.refreshToken(), Duration.ofDays(AuthService.REFRESH_DAYS)).toString()).body(session.response());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken, HttpServletRequest request) {
        verifyOrigin(request);
        try {
            AuthService.Session session = auth.refresh(refreshToken);
            if (session == null) throw new AuthException(HttpStatus.FORBIDDEN, "This account is disabled. Contact your administrator.");
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, refreshCookie(session.refreshToken(), Duration.ofDays(AuthService.REFRESH_DAYS)).toString()).body(session.response());
        } catch (AuthException ex) {
            ResponseEntity.BodyBuilder response = ResponseEntity.status(ex.getStatus());
            return response.header(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO).toString()).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken, HttpServletRequest request) {
        verifyOrigin(request); auth.logout(refreshToken);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO).toString()).build();
    }

    @GetMapping("/me")
    public AuthUserDTO me(@AuthenticationPrincipal AppPrincipal principal) { return auth.currentUser(principal); }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal AppPrincipal principal, @Valid @RequestBody ChangePasswordRequestDTO request) {
        if (!request.newPassword().equals(request.confirmPassword())) throw new org.example.ems.Exception.AuthException(HttpStatus.BAD_REQUEST, "The passwords do not match.");
        passwordPolicy.validate(request.newPassword()); auth.changePassword(principal, request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponseDTO> forgot(@Valid @RequestBody ForgotPasswordRequestDTO request) {
        PasswordResetService.RequestResult result = passwordReset.requestReset(request.email());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ForgotPasswordResponseDTO(result.requestId(), result.message()));
    }

    @PostMapping("/verify-otp")
    public ResetVerifiedDTO verify(@Valid @RequestBody VerifyOtpRequestDTO request) { return passwordReset.verifyOtp(request.requestId(), request.otp()); }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> reset(@Valid @RequestBody ResetPasswordRequestDTO request) {
        passwordReset.resetPassword(request.resetToken(), request.newPassword(), request.confirmPassword());
        return ResponseEntity.noContent().build();
    }

    private ResponseCookie refreshCookie(String value, Duration maxAge) {
        return ResponseCookie.from(REFRESH_COOKIE, value).httpOnly(true).secure(secureCookie)
                .sameSite(secureCookie ? "None" : "Lax").path("/api/auth").maxAge(maxAge).build();
    }
    private void verifyOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin == null || Arrays.stream(allowedOrigins).noneMatch(origin::equals))
            throw new AuthException(HttpStatus.FORBIDDEN, "Request origin is not allowed.");
    }
}
