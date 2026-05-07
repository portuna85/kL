package com.kraft.lotto.web.api.recommendation;

import com.kraft.lotto.domain.recommendation.RecommendationMode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateRecommendationRequest(
        @NotNull RecommendationMode mode,
        @Min(1) @Max(100) int lines,
        @Size(max = 6) List<Integer> includeNumbers,
        @Size(max = 44) List<Integer> excludeNumbers,
        Integer overlapLimit,
        @Size(max = 200) String memo
) {
}
