package com.tgonzalez.demoapi.user.infrastructure.security;

import com.tgonzalez.demoapi.user.infrastructure.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceImplTest {

    private JwtServiceImpl jwtService;

    @BeforeEach
    void setup() {
        JwtConfig config = new JwtConfig("supersecretkeysupersecretkeysupersecretkey1234", 3600000L);
        jwtService = new JwtServiceImpl(config);
    }

    @Test
    @DisplayName("generateToken should create a valid token and extract username")
    void generateAndValidateToken() {
        String token = jwtService.generateToken("alice");

        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.extractUsername(token)).isEqualTo("alice");
    }

    @Test
    @DisplayName("isTokenValid should return false for malformed token")
    void invalidToken() {
        assertThat(jwtService.isTokenValid("not-a-token")).isFalse();
    }

    @Test
    @DisplayName("parse should return claims for a valid token")
    void parseValidToken() {
        String token = jwtService.generateToken("bob");

        Claims claims = jwtService.parse(token);

        assertThat(claims.getSubject()).isEqualTo("bob");
    }

    @Test
    @DisplayName("parse should throw for invalid token")
    void parseInvalidToken() {
        assertThrows(JwtException.class, () -> jwtService.parse("broken-token"));
    }
}
