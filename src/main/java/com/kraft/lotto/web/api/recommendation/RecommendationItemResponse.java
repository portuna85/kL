package com.kraft.lotto.web.api.recommendation;

import java.util.List;

public record RecommendationItemResponse(
        Long id,
        List<Integer> numbers,
        int sum,
        int oddCount
) {
}
