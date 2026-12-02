package com.lms.aiservice.security;

import com.cyberlearnix.security.SharedJwtValidator;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtTokenFilter extends OncePerRequestFilter {

    private final SharedJwtValidator jwtValidator;

    public static final String RAW_TOKEN_ATTRIBUTE = "AI_RAW_JWT_TOKEN";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Always reset security context for incoming request
        SecurityContextHolder.clearContext();

        String authHeader = request.getHeader("Authorization");

        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            String jwt = authHeader.substring(7).trim();

            if (jwtValidator.isTokenValid(jwt)) {
                try {
                    Claims claims = jwtValidator.validateToken(jwt);
                    String subject = claims.getSubject();
                    UUID userId = UUID.fromString(subject);
                    String role = claims.get("role", String.class);
                    if (role == null || role.isBlank()) {
                        role = "STUDENT";
                    }

                    // Security check: If gateway or client passed an X-User-Id header, verify it matches token
                    String headerUserId = request.getHeader("X-User-Id");
                    if (StringUtils.hasText(headerUserId) && !headerUserId.equalsIgnoreCase(subject)) {
                        log.warn("Header X-User-Id '{}' does not match validated token subject '{}'. Rejecting forged header.",
                                headerUserId, subject);
                        // We strictly override with the validated token's subject
                    }

                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    String authorityName = role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase();
                    authorities.add(new SimpleGrantedAuthority(authorityName));

                    if (role.toUpperCase().contains("ADMIN")) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                    }

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userId, null, authorities);

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    // Preserve raw token for authorized downstream service-to-service calls on behalf of student
                    request.setAttribute(RAW_TOKEN_ATTRIBUTE, jwt);
                    log.debug("Authenticated student '{}' with role '{}'", userId, authorityName);
                } catch (Exception e) {
                    log.warn("JWT validation failed: {}", e.getMessage());
                    SecurityContextHolder.clearContext();
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
