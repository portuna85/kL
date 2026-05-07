package com.kraft.lotto.web.api.recommendation;

import jakarta.validation.constraints.Size;

public record UpdateRecommendationMemoRequest(
        @Size(max = 200) String memo
) {
}
