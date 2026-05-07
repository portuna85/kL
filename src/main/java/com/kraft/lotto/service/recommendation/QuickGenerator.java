package com.kraft.lotto.service.recommendation;

import com.kraft.core.common.SixNumberSet;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;

@Component
public class QuickGenerator implements RecommendationGenerator {

    private final RecommendationNumberFactory factory;

    public QuickGenerator(RecommendationNumberFactory factory) {
        this.factory = factory;
    }

    @Override
    public GeneratedRecommendations generate(RecommendationGenerateCommand command) {
        List<SixNumberSet> sets = factory.createMultiple(
                command.lines(),
                new HashSet<>(command.includeNumbers() == null ? List.of() : command.includeNumbers()),
                new HashSet<>(command.excludeNumbers() == null ? List.of() : command.excludeNumbers())
        );
        return new GeneratedRecommendations(sets, null);
    }
}
