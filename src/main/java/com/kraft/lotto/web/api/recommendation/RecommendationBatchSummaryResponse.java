package com.kraft.lotto.web.api.recommendation;

import com.kraft.lotto.domain.recommendation.RecommendationMode;

import java.time.Instant;

public record RecommendationBatchSummaryResponse(
        Long id,
        RecommendationMode mode,
        int requestedLines,
        String memo,
        Instant createdAt,
        int itemCount
) {
}
