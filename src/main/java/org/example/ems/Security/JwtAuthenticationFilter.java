package org.example.ems.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.ems.Entity.UserAccount;
import org.example.ems.Repository.UserAccountRepository;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenService tokens;
    private final UserAccountRepository users;
    private final JsonMapper jsonMapper;
    public JwtAuthenticationFilter(JwtTokenService tokens, UserAccountRepository users, JsonMapper jsonMapper) {
        this.tokens = tokens; this.users = users; this.jsonMapper = jsonMapper;
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) { chain.doFilter(request, response); return; }
        try {
            Claims claims = tokens.parseAccessToken(header.substring(7));
            Object userIdClaim = claims.get("userId");
            if (!(userIdClaim instanceof Number userNumber)) throw new JwtException("Missing user id");
            Long userId = userNumber.longValue();
            UserAccount user = users.findById(userId).orElseThrow(() -> new JwtException("Unknown user"));
            Object tokenVersionClaim = claims.get("tokenVersion");
            Number tokenVersion = tokenVersionClaim instanceof Number value ? value : null;
            if (!user.isEnabled() || user.isAccountLocked() || tokenVersion == null || tokenVersion.intValue() != user.getTokenVersion()) throw new JwtException("Account is disabled or token was revoked");
            AppPrincipal principal = new AppPrincipal(user.getId(), user.getEmail(), user.getRole(), user.getEmployee() == null ? null : user.getEmployee().getId());
            var auth = new UsernamePasswordAuthenticationToken(principal, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
            SecurityContextHolder.getContext().setAuthentication(auth);
            chain.doFilter(request, response);
        } catch (JwtException | IllegalArgumentException ex) {
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            jsonMapper.writeValue(response.getOutputStream(), java.util.Map.of("status", 401, "message", "Invalid or expired access token"));
        }
    }
}
