package com.kraft.lotto.service.recommendation;

import com.kraft.core.common.SixNumberSet;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 줄 사이의 번호 겹침을 제한하여 다양성을 높이는 생성기.
 * <p>승률 향상이 아닌 사용자 체감 만족도를 위한 모드.
 */
@Component
public class CoverageGenerator implements RecommendationGenerator {

    private static final int COVERAGE_ATTEMPTS = 500;

    private final RecommendationNumberFactory factory;

    public CoverageGenerator(RecommendationNumberFactory factory) {
        this.factory = factory;
    }

    @Override
    public GeneratedRecommendations generate(RecommendationGenerateCommand command) {
        Set<Integer> include = new HashSet<>(command.includeNumbers() == null ? List.of() : command.includeNumbers());
        Set<Integer> exclude = new HashSet<>(command.excludeNumbers() == null ? List.of() : command.excludeNumbers());
        int overlapLimit = command.overlapLimit() == null ? 3 : command.overlapLimit();
        if (overlapLimit < 0 || overlapLimit > 6) {
            throw new IllegalArgumentException("overlapLimit은 0~6 사이여야 합니다.");
        }

        List<SixNumberSet> accepted = new ArrayList<>();
        boolean degraded = false;
        for (int i = 0; i < command.lines(); i++) {
            SixNumberSet candidate = null;
            for (int attempt = 0; attempt < COVERAGE_ATTEMPTS; attempt++) {
                SixNumberSet trial = factory.create(include, exclude);
                if (overlapOk(trial, accepted, overlapLimit)) {
                    candidate = trial;
                    break;
                }
            }
            if (candidate == null) {
                candidate = factory.create(include, exclude);
                degraded = true;
            }
            accepted.add(candidate);
        }
        String warning = degraded
                ? "일부 줄은 겹침 제한(%d) 안에서 만들지 못해 best-effort로 생성했습니다.".formatted(overlapLimit)
                : null;
        return new GeneratedRecommendations(accepted, warning);
    }

    private boolean overlapOk(SixNumberSet candidate, List<SixNumberSet> accepted, int limit) {
        for (SixNumberSet existing : accepted) {
            if (candidate.matchCount(existing) > limit) {
                return false;
            }
        }
        return true;
    }
}
