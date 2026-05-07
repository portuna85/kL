package com.kraft.lotto.service.recommendation;

import com.kraft.core.common.SixNumberSet;
import com.kraft.lotto.domain.recommendation.RecommendationMode;

import java.util.List;

public interface RecommendationGenerator {
    GeneratedRecommendations generate(RecommendationGenerateCommand command);
}
