package com.kraft.lotto.service.recommendation;

import com.kraft.core.common.SixNumberSet;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class ConstraintGenerator implements RecommendationGenerator {

    private final RecommendationNumberFactory factory;

    public ConstraintGenerator(RecommendationNumberFactory factory) {
        this.factory = factory;
    }

    @Override
    public GeneratedRecommendations generate(RecommendationGenerateCommand command) {
        Set<Integer> include = new HashSet<>(command.includeNumbers() == null ? List.of() : command.includeNumbers());
        Set<Integer> exclude = new HashSet<>(command.excludeNumbers() == null ? List.of() : command.excludeNumbers());
        List<SixNumberSet> sets = factory.createMultiple(command.lines(), include, exclude);
        return new GeneratedRecommendations(sets, null);
    }
}
