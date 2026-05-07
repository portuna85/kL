package com.kraft.lotto.service.winning;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kraft.lotto.winning.fetch")
public record WinningFetchProperties(
        String baseUrl,
        String cron,
        String zone
) {
}
