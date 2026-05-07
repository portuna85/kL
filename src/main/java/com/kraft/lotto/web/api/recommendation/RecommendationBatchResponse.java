package com.kraft.lotto.web.api.recommendation;

import com.kraft.lotto.domain.recommendation.RecommendationMode;

import java.time.Instant;
import java.util.List;

public record RecommendationBatchResponse(
        Long id,
        RecommendationMode mode,
        int requestedLines,
        String memo,
        Instant createdAt,
        List<RecommendationItemResponse> items,
        String warning
) {
}
