package com.tgonzalez.demoapi.user.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.stereotype.Service;
import java.security.Key;

@Service
public interface JwtService {
    public Key getSignKey();
    public String generateToken(String username);
    public String extractUsername(String token);
    public boolean isTokenValid(String token);
    Claims parse(String token) throws JwtException;
}
