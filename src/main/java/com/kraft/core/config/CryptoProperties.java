package com.kraft.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kraft.crypto")
public record CryptoProperties(String aesKey) {
}
