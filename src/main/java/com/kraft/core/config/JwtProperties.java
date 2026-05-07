package com.kraft.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kraft.security.jwt")
public record JwtProperties(
        String secret,
        long ttl
) {
}
