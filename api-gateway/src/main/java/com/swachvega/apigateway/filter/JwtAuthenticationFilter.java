package com.swachvega.apigateway.filter;



import com.swachvega.apigateway.security.SimpleJwtTokenProvider;

import io.jsonwebtoken.JwtException;

import org.springframework.data.redis.core.ReactiveRedisTemplate;

import lombok.extern.slf4j.Slf4j;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;

import org.springframework.cloud.gateway.filter.GlobalFilter;

import org.springframework.core.Ordered;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;



import java.util.List;

import java.util.Map;



@Component

@Slf4j

public class JwtAuthenticationFilter implements GlobalFilter, Ordered {



    private final SimpleJwtTokenProvider jwtTokenProvider;

    private final ReactiveRedisTemplate<String, Object> redisTemplate;



    // Public endpoints that don't require authentication. These values mirror the

    // actual security rules in the user-service and other downstream services.

    private static final List<String> PUBLIC_PATHS = List.of(
            // AI service public health & readiness
            "/api/v1/ai/health",
            "/api/v1/ai/ready",

            // Public CMS Landing Page endpoints
            "/api/v1/public/**",
            "/adminservice/api/v1/public/**",
            "/api/v1/instructors/subjects",
            // Admin service - public authentication
            "/api/v1/admin/register",
            "/api/v1/admin/login",
            "/api/v1/admin/login/**",
            "/api/v1/admin/password/**",

            // User service - public authentication and social login

            "/api/v1/auth/login",

            "/api/v1/auth/login/**",
            "/api/v1/auth/login/otp/resend",
            "/api/v1/auth/password/otp/resend",

            "/api/v1/auth/register",

            "/api/v1/auth/register/email",

            "/api/v1/auth/register/resend-otp",

            "/api/v1/auth/verify-email",

            "/api/v1/auth/refresh",

            "/api/v1/auth/password/forgot",

            "/api/v1/auth/password/verify-otp",

            "/api/v1/auth/password/reset",

            "/api/v1/auth/otp/resend",
            "/api/v1/auth/social-login",
            "/api/v1/auth/social-login/**",
            "/api/v1/auth/oauth/**",
            "/oauth2/**",
            "/login/oauth2/**",
            "/api/v1/users/login/social",
            "/api/v1/users/photo/**",

            // Course service – public course browsing
            "/api/v1/courses",
            "/api/v1/courses/*",
            "/api/v1/courses/*/details",
            "/api/v1/courses/*/curriculum",
            "/api/v1/courses/*/sections",
            "/api/v1/courses/*/requirements",
            "/api/v1/courses/*/outcomes",
            "/api/v1/courses/*/materials",
            "/api/v1/courses/*/faqs",
            "/api/v1/sections/*/lectures",
            "/api/v1/courses/*/preview",
            "/api/v1/courses/*/students",
            "/api/v1/courses/*/impressions",
            "/api/v1/courses/*/discussions",
            "/api/v1/courses/*/discussions/**",
            "/api/v1/courses/discussions/**",

            // Public banners
            "/api/v1/banners",
            "/api/v1/banners/**",
            "/api/v1/banners/target/*",
            "/api/v1/banners/*/impression",
            "/api/v1/banners/*/click",
            "/api/v1/banners/*/conversion",

            // Course service internal enrollment (payment service)

            "/api/v1/enrollments/internal/enroll",
            "/api/v1/certificates/verify/**",
            "/api/v1/certificates/verify/*",

            // Review service – public course reviews

            "/api/v1/reviews/course/**",

            // Actuator / health

            "/actuator/**",

            "/health/**",

            // Real-time WebSocket endpoints
            "/ws/**",

            // Swagger / OpenAPI docs

            "/swagger-ui/**",

            "/swagger-ui.html",

            "/v3/api-docs/**",

            "/userservice/swagger-ui/**",

            "/userservice/v3/api-docs/**",

            "/courseservice/swagger-ui/**",

            "/courseservice/v3/api-docs/**",

            "/cartservice/swagger-ui/**",

            "/cartservice/v3/api-docs/**",

            "/couponservice/swagger-ui/**",

            "/couponservice/v3/api-docs/**",

            "/wishlistservice/swagger-ui/**",

            "/wishlistservice/v3/api-docs/**",

            "/adminservice/swagger-ui/**",

            "/adminservice/v3/api-docs/**",

            // Security verification – email CTA links (no login required)

            "/api/v1/security/verify-activity",

            "/api/v1/security/confirm-activity",

            "/api/v1/security/report-compromised");



    public JwtAuthenticationFilter(SimpleJwtTokenProvider jwtTokenProvider, ReactiveRedisTemplate<String, Object> redisTemplate) {

        this.jwtTokenProvider = jwtTokenProvider;

        this.redisTemplate = redisTemplate;

    }



    @Override

    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String rawPath = exchange.getRequest().getPath().value();

        String path = normalizePath(rawPath);

        String method = exchange.getRequest().getMethod().name();



        log.info("Processing request: {} {} (normalized: {}) - Checking if public path", method, rawPath, path);

        // Skip authentication for OPTIONS preflight requests (CORS)
        if ("OPTIONS".equalsIgnoreCase(method)) {
            log.info("OPTIONS preflight request detected, skipping authentication: {}", path);
            return chain.filter(exchange);
        }

        // Skip authentication for public paths

        if (isPublicPath(path)) {

            log.info("Public path detected, skipping authentication: {}", path);

            return chain.filter(exchange);

        }



        log.info("Protected path detected, checking authentication: {}", path);



        // Extract token from Authorization header

        String authHeader = exchange.getRequest()

                .getHeaders()

                .getFirst(HttpHeaders.AUTHORIZATION);



        log.info("Authorization header for path {}: {}", path, authHeader != null ? "Bearer ***" : "missing");



        String token = jwtTokenProvider.extractTokenFromHeader(authHeader);
        if (token == null || token.isEmpty()) {
            org.springframework.http.HttpCookie cookie = exchange.getRequest().getCookies().getFirst("accessToken");
            if (cookie != null && !cookie.getValue().isEmpty()) {
                token = cookie.getValue();
            }
        }

        // Token fingerprinting for tracing
        String tokenFingerprint = token != null ? token.substring(0, Math.min(8, token.length())) : "null";
        int tokenLength = token != null ? token.length() : 0;
        log.info("Token fingerprint: {}, length: {} for path: {}", tokenFingerprint, tokenLength, path);

        if (token == null || token.isEmpty()) {
            log.warn("No valid token found for protected path: {}", path);
            return unauthorizedResponse(exchange, "Missing or invalid authorization token");
        }

        final String finalToken = token;
        log.info("Token extracted successfully, validating for path: {}", path);

        // Validate token
        String blacklistKey = "blacklist:token:" + finalToken;

        return redisTemplate.hasKey(blacklistKey)
                .flatMap(isBlacklisted -> {
                    if (Boolean.TRUE.equals(isBlacklisted)) {
                        log.warn("Token is blacklisted (logged out): {}", finalToken.substring(0, Math.min(10, finalToken.length())) + "...");
                        return unauthorizedResponse(exchange, "Token has been logged out");
                    }

                    return jwtTokenProvider.validateAccessToken(finalToken)
                            .doOnNext(claims -> {
                                log.info("Token validated successfully for user: {} on path: {}", claims.get("sub"), path);
                                log.info("Gateway validated token fingerprint: {}, issuer: {}, audience: {}, subject: {}", 
                                    tokenFingerprint, claims.get("iss"), claims.get("aud"), claims.get("sub"));
                            })
                            .flatMap(claims -> {
                                // Add user info to request headers and delegate to downstream service
                                ServerWebExchange modifiedExchange = addUserHeaders(exchange, claims, finalToken);
                                log.info("Proceeding to downstream service for path: {}", path);
                                return chain.filter(modifiedExchange);
                            });
                })

                .switchIfEmpty(Mono.defer(() -> {

                    // If the response is already committed downstream, avoid noisy logs and skip

                    // writing again

                    if (exchange.getResponse().isCommitted()) {

                        // Do not log after commit; benign empty due to downstream completion

                        return Mono.empty();

                    }

                    // Downgrade to WARN to avoid alarming logs for expected empty cases

                    log.warn("Token validation failed - empty result (likely expired or invalid type) for path: {}",

                            path);

                    return unauthorizedResponse(exchange, "Invalid or expired token");

                }))

                .onErrorResume(ex -> {

                    if (exchange.getResponse().isCommitted()) {

                        // Do not log after the response has been committed by downstream

                        return Mono.empty();

                    }

                    // Only treat JWT-related problems as authentication failures

                    if (ex instanceof JwtException) {

                        // Downgrade to WARN; provide minimal token context

                        log.warn("Token validation failed for path {}: {} - Token: {}", path, ex.getMessage(),

                                finalToken.length() > 10 ? finalToken.substring(0, 10) + "..." : finalToken);

                        return unauthorizedResponse(exchange, "Invalid or expired token: " + ex.getMessage());

                    }



                    // For non-JWT errors (e.g. downstream connection refused), propagate as 5xx

                    log.error("Downstream error after successful authentication for path {}: {}", path, ex.getMessage(),

                            ex);

                    return Mono.error(ex);

                });

    }



    private boolean isPublicPath(String path) {

        String normalized = normalizePath(path);

        for (String pattern : PUBLIC_PATHS) {

            if (matchesPublicPattern(normalized, pattern)) {

                return true;

            }

        }

        return false;

    }



    private boolean matchesPublicPattern(String path, String pattern) {

        String normalizedPattern = normalizePath(pattern);

        if (normalizedPattern.endsWith("/**")) {

            String prefix = normalizedPattern.substring(0, normalizedPattern.length() - 3);

            return path.equals(prefix) || path.startsWith(prefix + "/");

        }



        if (normalizedPattern.contains("*")) {

            String[] patternParts = normalizedPattern.split("/");

            String[] pathParts = path.split("/");

            if (patternParts.length != pathParts.length) {

                return false;

            }

            for (int i = 0; i < patternParts.length; i++) {

                if ("*".equals(patternParts[i])) {

                    continue;

                }

                if (!patternParts[i].equals(pathParts[i])) {

                    return false;

                }

            }

            return true;

        }



        return path.equals(normalizedPattern);

    }



    private String normalizePath(String p) {

        if (p == null || p.isEmpty())

            return "/";

        // Collapse multiple slashes to a single slash to avoid mismatches like

        // "/api/merchant//verify-otp/mobile"

        String normalized = p.replaceAll("/{2,}", "/");

        // Ensure leading slash

        if (!normalized.startsWith("/")) {

            normalized = "/" + normalized;

        }

        // Remove trailing slash except for root

        if (normalized.length() > 1 && normalized.endsWith("/")) {

            normalized = normalized.substring(0, normalized.length() - 1);

        }

        return normalized;

    }



    private String stripTrailingSlash(String s) {

        if (s == null || s.isEmpty() || "/".equals(s))

            return "/";

        if (s.endsWith("/") && s.length() > 1)

            return s.substring(0, s.length() - 1);

        return s;

    }



    private ServerWebExchange addUserHeaders(ServerWebExchange exchange, Map<String, Object> claims, String token) {

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || authHeader.isBlank()) {
            if (token != null && !token.isBlank()) {
                authHeader = "Bearer " + token;
            }
        }

        // Resolve subject with fallbacks
        String sub = claims.get("sub") != null ? String.valueOf(claims.get("sub")) : null;
        String phoneNumber = claims.get("phoneNumber") != null ? String.valueOf(claims.get("phoneNumber")) : null;
        String mobileNumber = claims.get("mobileNumber") != null ? String.valueOf(claims.get("mobileNumber")) : null;
        String userIdClaim = claims.get("userId") != null ? String.valueOf(claims.get("userId")) : null;
        String merchantIdClaim = claims.get("merchantId") != null ? String.valueOf(claims.get("merchantId")) : null;

        // Backward compatibility: some tokens may carry registrationId as merchantId
        if ((merchantIdClaim == null || merchantIdClaim.isBlank()) && claims.get("registrationId") != null) {
            merchantIdClaim = String.valueOf(claims.get("registrationId"));
        }

        String resolvedUserId = (sub != null && !sub.isBlank()) ? sub
                : (phoneNumber != null && !phoneNumber.isBlank()) ? phoneNumber
                        : (mobileNumber != null && !mobileNumber.isBlank()) ? mobileNumber : "";

        if (userIdClaim != null && !userIdClaim.isBlank()) {
            resolvedUserId = userIdClaim;
        }

        String usernameClaim = claims.get("username") != null ? String.valueOf(claims.get("username")) : null;
        if ("null".equalsIgnoreCase(usernameClaim)) usernameClaim = null;

        String emailClaim = claims.get("email") != null ? String.valueOf(claims.get("email")) : null;
        if ("null".equalsIgnoreCase(emailClaim)) emailClaim = null;

        String resolvedUsername = (usernameClaim != null && !usernameClaim.isBlank()) ? usernameClaim
                : (emailClaim != null && !emailClaim.isBlank()) ? emailClaim
                        : (phoneNumber != null && !phoneNumber.isBlank()) ? phoneNumber
                                : (mobileNumber != null && !mobileNumber.isBlank()) ? mobileNumber
                                        : (resolvedUserId != null && !resolvedUserId.isBlank()) ? resolvedUserId : null;

        // Determine best role
        String bestRole = null;
        Object rolesClaim = claims.get("roles");
        if (rolesClaim == null) rolesClaim = claims.get("authorities");

        if (rolesClaim instanceof String rs) {
            String up = rs.toUpperCase();
            if (up.contains("MAIN_ADMIN")) bestRole = "MAIN_ADMIN";
            else if (up.contains("SUB_ADMIN")) bestRole = "SUB_ADMIN";
        } else if (rolesClaim instanceof java.util.Collection<?> col) {
            for (Object r : col) {
                if (r == null) continue;
                String up = String.valueOf(r).toUpperCase();
                if (up.contains("MAIN_ADMIN")) {
                    bestRole = "MAIN_ADMIN";
                    break;
                }
                if (up.contains("SUB_ADMIN")) {
                    bestRole = bestRole == null ? "SUB_ADMIN" : bestRole;
                }
            }
        }

        if (bestRole == null && claims.get("role") != null) {
            bestRole = String.valueOf(claims.get("role"));
        }

        final String finalAuthHeader = authHeader;
        final String finalResolvedUserId = resolvedUserId;
        final String finalResolvedUsername = resolvedUsername != null ? resolvedUsername : "";
        final String finalBestRole = bestRole != null ? bestRole : String.valueOf(claims.get("role"));
        final String finalSessionId = String.valueOf(claims.get("sessionId"));
        final String finalMerchantId = merchantIdClaim;
        final String finalEmail = claims.get("email") != null ? String.valueOf(claims.get("email")) : null;
        final String finalFullName = claims.get("fullName") != null ? String.valueOf(claims.get("fullName")) : null;
        final String finalAdminId = claims.get("adminId") != null ? String.valueOf(claims.get("adminId")) : null;
        final String finalPhone = (phoneNumber != null && !phoneNumber.isBlank()) ? phoneNumber : ((mobileNumber != null && !mobileNumber.isBlank()) ? mobileNumber : null);
        final String finalIat = claims.get("iat") != null ? String.valueOf(claims.get("iat")) : null;
        final String finalExp = claims.get("exp") != null ? String.valueOf(claims.get("exp")) : null;
        final String finalJti = claims.get("jti") != null ? String.valueOf(claims.get("jti")) : null;

        org.springframework.http.HttpHeaders safeHeaders = new org.springframework.http.HttpHeaders();
        exchange.getRequest().getHeaders().forEach(safeHeaders::addAll);
        
        safeHeaders.set("X-User-Id", finalResolvedUserId);
        safeHeaders.set("X-Username", finalResolvedUsername);
        safeHeaders.set("X-User-Role", finalBestRole);
        safeHeaders.set("X-Session-Id", finalSessionId);
        
        if (finalAuthHeader != null && !finalAuthHeader.isBlank()) {
            safeHeaders.set(org.springframework.http.HttpHeaders.AUTHORIZATION, finalAuthHeader);
        }
        if (finalMerchantId != null && !finalMerchantId.isBlank()) {
            safeHeaders.set("X-Merchant-Id", finalMerchantId);
        }
        if (finalEmail != null) {
            safeHeaders.set("X-User-Email", finalEmail);
        }
        if (finalFullName != null) {
            safeHeaders.set("X-User-FullName", finalFullName);
        }
        if (finalAdminId != null) {
            safeHeaders.set("X-Admin-Id", finalAdminId);
        }
        if (finalPhone != null) {
            safeHeaders.set("X-User-Phone", finalPhone);
        }
        if (finalIat != null) {
            safeHeaders.set("X-Token-IssuedAt", finalIat);
        }
        if (finalExp != null) {
            safeHeaders.set("X-Token-ExpiresAt", finalExp);
        }
        if (finalJti != null) {
            safeHeaders.set("X-Token-Id", finalJti);
        }
        
        ServerHttpRequest mutatedRequest = new org.springframework.http.server.reactive.ServerHttpRequestDecorator(exchange.getRequest()) {
            @Override
            public org.springframework.http.HttpHeaders getHeaders() {
                return safeHeaders;
            }
        };

        return exchange.mutate().request(mutatedRequest).build();
    }



    private boolean hasAdminRole(Map<String, Object> claims) {

        Object roles = claims.get("roles");

        if (roles == null)

            roles = claims.get("authorities");

        if (roles == null)

            roles = claims.get("role");

        if (roles == null)

            return false;

        if (roles instanceof String s) {

            String normalized = s.toUpperCase();

            if (normalized.contains("MAIN_ADMIN") || normalized.contains("SUB_ADMIN"))

                return true;

            for (String part : normalized.split("[ ,]")) {

                if ("MAIN_ADMIN".equals(part) || "SUB_ADMIN".equals(part))

                    return true;

            }

            return false;

        }

        if (roles instanceof java.util.Collection<?> col) {

            for (Object r : col) {

                if (r != null) {

                    String ru = String.valueOf(r).toUpperCase();

                    if ("MAIN_ADMIN".equals(ru) || "SUB_ADMIN".equals(ru) || ru.contains("MAIN_ADMIN") || ru.contains("SUB_ADMIN"))

                        return true;

                }

                if (r instanceof java.util.Map<?, ?> m) {

                    Object v = m.get("authority");

                    if (v != null) {

                        String vu = String.valueOf(v).toUpperCase();

                        if (vu.contains("MAIN_ADMIN") || vu.contains("SUB_ADMIN"))

                            return true;

                    }

                }

            }

            return false;

        }

        return false;

    }



    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        return errorResponse(exchange, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message);

    }



    private Mono<Void> forbiddenResponse(ServerWebExchange exchange, String message) {
        return errorResponse(exchange, HttpStatus.FORBIDDEN, "FORBIDDEN", message);
    }

    private Mono<Void> errorResponse(
            ServerWebExchange exchange, HttpStatus status, String code, String message) {
        log.warn("{}: {}", code, message);
        var response = exchange.getResponse();
        if (response.isCommitted()) {
            return Mono.empty();
        }

        String traceId = exchange.getRequest().getHeaders().getFirst("X-Trace-Id");
        if (traceId == null || traceId.isBlank()) {
            traceId = java.util.UUID.randomUUID().toString();
        }
        response.setStatusCode(status);
        response.getHeaders().set("Content-Type", "application/json");
        response.getHeaders().set("X-Trace-Id", traceId);

        String escapedMessage = message.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
        String errorBody = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"code\":\"%s\",\"message\":\"%s\",\"path\":\"%s\",\"traceId\":\"%s\"}",
                java.time.Instant.now(), status.value(), code, escapedMessage,
                exchange.getRequest().getPath().value(), traceId);
        var buffer = response.bufferFactory().wrap(errorBody.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));

    }



    @Override

    public int getOrder() {

        return -100; // Execute before other filters

    }

}


