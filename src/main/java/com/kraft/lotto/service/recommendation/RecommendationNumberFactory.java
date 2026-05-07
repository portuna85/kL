package com.kraft.lotto.service.recommendation;

import com.kraft.core.common.SixNumberSet;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class RecommendationNumberFactory {

    private static final int MAX_NUMBER = 45;
    private static final int REQUIRED = 6;
    private static final int MAX_ATTEMPTS = 1000;

    private final SecureRandom secureRandom = new SecureRandom();

    public SixNumberSet create(Set<Integer> include, Set<Integer> exclude) {
        validateConstraints(include, exclude);
        Set<Integer> selected = new HashSet<>(include);
        int attempts = 0;
        while (selected.size() < REQUIRED && attempts < MAX_ATTEMPTS) {
            int candidate = secureRandom.nextInt(MAX_NUMBER) + 1;
            if (!exclude.contains(candidate)) {
                selected.add(candidate);
            }
            attempts++;
        }
        if (selected.size() < REQUIRED) {
            throw new IllegalArgumentException("제약조건이 너무 엄격하여 번호를 생성할 수 없습니다.");
        }
        return SixNumberSet.from(new ArrayList<>(selected));
    }

    public List<SixNumberSet> createMultiple(int lines, Set<Integer> include, Set<Integer> exclude) {
        if (lines < 1 || lines > 100) {
            throw new IllegalArgumentException("lines는 1~100 사이여야 합니다.");
        }
        List<SixNumberSet> results = new ArrayList<>(lines);
        for (int i = 0; i < lines; i++) {
            results.add(create(include, exclude));
        }
        return results;
    }

    private void validateConstraints(Set<Integer> include, Set<Integer> exclude) {
        if (include == null || exclude == null) {
            throw new IllegalArgumentException("include/exclude는 null일 수 없습니다.");
        }
        if (include.size() > REQUIRED) {
            throw new IllegalArgumentException("포함 번호는 6개를 초과할 수 없습니다.");
        }
        for (int n : include) {
            if (n < 1 || n > MAX_NUMBER) {
                throw new IllegalArgumentException("포함 번호 범위는 1~45 입니다.");
            }
            if (exclude.contains(n)) {
                throw new IllegalArgumentException("포함과 제외에 같은 번호가 있습니다: " + n);
            }
        }
        for (int n : exclude) {
            if (n < 1 || n > MAX_NUMBER) {
                throw new IllegalArgumentException("제외 번호 범위는 1~45 입니다.");
            }
        }
        if (MAX_NUMBER - exclude.size() < REQUIRED) {
            throw new IllegalArgumentException("제외 번호가 너무 많아 6개를 만들 수 없습니다.");
        }
    }
}
