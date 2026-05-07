package com.kraft.lotto.service.recommendation;

import com.kraft.lotto.domain.recommendation.RecommendationMode;

import java.util.List;

public record RecommendationGenerateCommand(
        RecommendationMode mode,
        int lines,
        List<Integer> includeNumbers,
        List<Integer> excludeNumbers,
        Integer overlapLimit,
        String memo
) {
}
