package com.kraft.lotto.service.winning;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kraft.lotto.winning.result.batch")
@SuppressWarnings("unused")
public record WinningResultBatchProperties(
        int chunkSize
) {
}


