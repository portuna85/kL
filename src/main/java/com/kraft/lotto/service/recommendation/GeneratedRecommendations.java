package com.kraft.lotto.service.recommendation;

import com.kraft.core.common.SixNumberSet;

import java.util.List;

public record GeneratedRecommendations(
        List<SixNumberSet> sets,
        String warning
) {
}
