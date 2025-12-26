package com.tgonzalez.demoapi.user.infrastructure.security;

import com.tgonzalez.demoapi.user.infrastructure.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public final class JwtServiceImpl implements JwtService {
    private final JwtConfig jwtConfig;
    Instant now = Instant.now();
    Duration ttl = Duration.ofHours(1);

    public JwtServiceImpl(final JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    @Override
    public Key getSignKey() {
        return Keys.hmacShaKeyFor(jwtConfig.secretKey().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String generateToken(final String username) {
        return Jwts.builder()
                   .setClaims(Map.of("roles", List.of("ADMIN")))
                   .setSubject(username)
                   .setIssuedAt(new Date(System.currentTimeMillis()))
                   .setExpiration(Date.from(now.plus(ttl)))
                   .signWith(getSignKey(), SignatureAlgorithm.HS256)
                   .compact();
    }

    @Override
    public String extractUsername(final String token) {
        return Jwts.parserBuilder()
                   .setSigningKey(getSignKey())
                   .build()
                   .parseClaimsJws(token)
                   .getBody()
                   .getSubject();
    }

    @Override
    public boolean isTokenValid(final String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    @Override
    public Claims parse(final String token) throws JwtException {
        return Jwts.parserBuilder()
                   .setSigningKey(getSignKey())
                   .build()
                   .parseClaimsJws(token)
                   .getBody();
    }
}
