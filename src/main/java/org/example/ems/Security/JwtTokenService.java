package org.example.ems.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.ems.Entity.UserAccount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtTokenService {
    public static final long ACCESS_SECONDS = 900;
    private final SecretKey signingKey;
    private final String resetHashSecret;
    private final SecureRandom random = new SecureRandom();

    public JwtTokenService(@Value("${security.jwt-secret:${JWT_SECRET:}}") String jwtSecret,
                           @Value("${security.password-reset-hash-secret:${PASSWORD_RESET_HASH_SECRET:}}") String resetHashSecret) {
        try {
            byte[] key = Decoders.BASE64.decode(jwtSecret);
            if (key.length < 32) throw new IllegalArgumentException("JWT_SECRET must decode to at least 32 bytes.");
            this.signingKey = Keys.hmacShaKeyFor(key);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("Configure JWT_SECRET as a base64 encoded secret of at least 32 bytes.", ex);
        }
        if (resetHashSecret == null || resetHashSecret.length() < 32)
            throw new IllegalStateException("Configure PASSWORD_RESET_HASH_SECRET with at least 32 characters.");
        this.resetHashSecret = resetHashSecret;
    }

    public String createAccessToken(UserAccount user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(user.getEmail()).claim("userId", user.getId())
                .claim("role", user.getRole().name()).claim("tokenVersion", user.getTokenVersion())
                .issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(ACCESS_SECONDS)))
                .id(UUID.randomUUID().toString()).signWith(signingKey).compact();
    }

    public Claims parseAccessToken(String token) {
        return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
    }

    public String randomOpaqueToken() {
        byte[] bytes = new byte[32]; random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String sixDigitOtp() { return String.format(java.util.Locale.ROOT, "%06d", random.nextInt(900_000) + 100_000); }

    public String secureHash(String purpose, String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(resetHashSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] bytes = mac.doFinal((purpose + ":" + value).getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(bytes);
        } catch (Exception ex) { throw new IllegalStateException("Secure hashing is unavailable.", ex); }
    }
}
