package com.kraft.lotto.web.api.recommendation;

import java.util.List;

public record RecommendationPageResponse(
        List<RecommendationBatchSummaryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext
) {
}
