package com.kraft.lotto.service.qr;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kraft.lotto.qr.fallback")
@SuppressWarnings("unused")
public record QrFallbackProperties(
        int connectTimeoutMs,
        int readTimeoutMs,
        Retry retry
) {
    public record Retry(
            int maxAttempts,
            int delayMs
    ) {
    }
}


