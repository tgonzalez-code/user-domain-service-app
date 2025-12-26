package com.tgonzalez.demoapi.user.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix = "jwt")
public record JwtConfig(
        String secretKey,
        Long expiration
) {
}
