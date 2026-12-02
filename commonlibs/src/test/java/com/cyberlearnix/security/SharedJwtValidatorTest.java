package com.cyberlearnix.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class SharedJwtValidatorTest {

    private static final String SECRET = "8c4e9d2f1a7b6c5d9e3f0a1b7c8d4e5f9a2b6c1d8e7f3a4b5c9d1e6f8a2b7c3";
    private static final String ISSUER = "cyberlearnix";
    private static final String AUDIENCE = "cyberlearnix-clients";

    private SharedJwtValidator validator;
    private SecretKey secretKey;

    @BeforeEach
    void setUp() {
        validator = new SharedJwtValidator(SECRET, ISSUER, AUDIENCE);
        secretKey = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("Valid Student Token: correctly parsed with claims preserved")
    void testValidStudentToken() {
        String studentId = UUID.randomUUID().toString();
        String token = validator.generateToken(studentId, "ROLE_STUDENT");

        assertTrue(validator.isTokenValid(token));
        Claims claims = validator.validateToken(token);
        assertNotNull(claims);
        assertEquals(studentId, claims.getSubject());
        assertEquals("ROLE_STUDENT", claims.get("role", String.class));
        assertEquals(ISSUER, claims.getIssuer());
        assertEquals(AUDIENCE, claims.getAudience().iterator().next());
        assertTrue(claims.getExpiration().after(new Date()));
    }

    @Test
    @DisplayName("Valid Instructor Token: correctly validated")
    void testValidInstructorToken() {
        String instructorId = UUID.randomUUID().toString();
        String token = validator.generateToken(instructorId, "ROLE_INSTRUCTOR");

        assertTrue(validator.isTokenValid(token));
        Claims claims = validator.validateToken(token);
        assertEquals(instructorId, claims.getSubject());
        assertEquals("ROLE_INSTRUCTOR", claims.get("role", String.class));
    }

    @Test
    @DisplayName("Valid Admin Token: correctly validated")
    void testValidAdminToken() {
        String adminId = UUID.randomUUID().toString();
        String token = validator.generateToken(adminId, "ROLE_MAIN_ADMIN");

        assertTrue(validator.isTokenValid(token));
        Claims claims = validator.validateToken(token);
        assertEquals(adminId, claims.getSubject());
        assertEquals("ROLE_MAIN_ADMIN", claims.get("role", String.class));
    }

    @Test
    @DisplayName("Expired Token: rejected as invalid")
    void testExpiredToken() {
        Date now = new Date();
        Date pastExpiry = new Date(now.getTime() - 10000); // 10s in past
        Date pastIssued = new Date(now.getTime() - 20000);

        String expiredToken = Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .issuer(ISSUER)
                .audience().add(AUDIENCE).and()
                .issuedAt(pastIssued)
                .expiration(pastExpiry)
                .signWith(secretKey)
                .compact();

        assertFalse(validator.isTokenValid(expiredToken));
        assertThrows(RuntimeException.class, () -> validator.validateToken(expiredToken));
    }

    @Test
    @DisplayName("Invalid Signature: token signed with wrong secret is rejected")
    void testInvalidSignature() {
        SecretKey wrongKey = Keys.hmacShaKeyFor("wrong-secret-key-that-is-at-least-256-bits-long-for-hmac-sha256!".getBytes(StandardCharsets.UTF_8));
        String forgedToken = Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .issuer(ISSUER)
                .audience().add(AUDIENCE).and()
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(wrongKey)
                .compact();

        assertFalse(validator.isTokenValid(forgedToken));
        assertThrows(RuntimeException.class, () -> validator.validateToken(forgedToken));
    }

    @Test
    @DisplayName("Wrong Issuer: token with foreign issuer is rejected")
    void testWrongIssuer() {
        String token = Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .issuer("malicious-foreign-issuer")
                .audience().add(AUDIENCE).and()
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(secretKey)
                .compact();

        assertFalse(validator.isTokenValid(token));
        assertThrows(RuntimeException.class, () -> validator.validateToken(token));
    }

    @Test
    @DisplayName("Wrong Audience: token with different audience is rejected")
    void testWrongAudience() {
        String token = Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .issuer(ISSUER)
                .audience().add("unexpected-audience").and()
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(secretKey)
                .compact();

        assertFalse(validator.isTokenValid(token));
        assertThrows(RuntimeException.class, () -> validator.validateToken(token));
    }

    @Test
    @DisplayName("Missing Audience: token without aud claim is rejected")
    void testMissingAudience() {
        String token = Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .issuer(ISSUER)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(secretKey)
                .compact();

        assertFalse(validator.isTokenValid(token));
        assertThrows(RuntimeException.class, () -> validator.validateToken(token));
    }

    @Test
    @DisplayName("Malformed Token: completely invalid format is rejected")
    void testMalformedToken() {
        assertFalse(validator.isTokenValid("not.a.valid.jwt.token"));
        assertFalse(validator.isTokenValid(""));
        assertFalse(validator.isTokenValid(null));
        assertThrows(RuntimeException.class, () -> validator.validateToken("invalid-garbage"));
    }

    @Test
    @DisplayName("Tampered Token: payload modification breaks signature verification")
    void testTamperedToken() {
        String validToken = validator.generateToken(UUID.randomUUID().toString(), "ROLE_STUDENT");
        String[] parts = validToken.split("\\.");
        // Alter payload base64 part
        String tamperedToken = parts[0] + ".eyJhZG1pbiI6dHJ1ZX0." + parts[2];

        assertFalse(validator.isTokenValid(tamperedToken));
        assertThrows(RuntimeException.class, () -> validator.validateToken(tamperedToken));
    }
}

