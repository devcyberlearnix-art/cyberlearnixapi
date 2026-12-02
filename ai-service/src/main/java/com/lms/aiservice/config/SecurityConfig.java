package com.lms.aiservice.config;

import com.cyberlearnix.error.ApiSecurityErrorWriter;
import com.cyberlearnix.logging.TraceIdFilter;
import com.lms.aiservice.security.JwtTokenFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenFilter jwtTokenFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) ->
                                ApiSecurityErrorWriter.write(request, response, 401,
                                        "UNAUTHORIZED", "Authentication is required: valid JWT token must be provided"))
                        .accessDeniedHandler((request, response, exception) ->
                                ApiSecurityErrorWriter.write(request, response, 403,
                                        "FORBIDDEN", "Insufficient permissions for requested AI resource")))
                .addFilterBefore(new TraceIdFilter(), org.springframework.security.web.context.SecurityContextHolderFilter.class)
                .addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        // Public Health & Readiness (no auth required)
                        .requestMatchers(HttpMethod.GET, "/api/v1/ai/health", "/api/v1/ai/ready").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info", "/actuator/prometheus").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/actuator", "/actuator/**").hasAnyRole("MAIN_ADMIN", "SUB_ADMIN", "ADMIN")

                        // OpenAPI Documentation
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // All AI endpoints require authenticated student or authorized user
                        .requestMatchers("/api/v1/ai/**").hasAnyRole("STUDENT", "USER", "INSTRUCTOR", "MAIN_ADMIN", "SUB_ADMIN", "ADMIN")

                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
