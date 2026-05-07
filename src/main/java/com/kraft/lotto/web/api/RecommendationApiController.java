package com.kraft.lotto.web.api;

import com.kraft.core.web.auth.CurrentMemberId;
import com.kraft.lotto.domain.recommendation.RecommendationMode;
import com.kraft.lotto.service.recommendation.RecommendationService;
import com.kraft.lotto.web.api.recommendation.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/lotto/recommendations")
public class RecommendationApiController {

    private final RecommendationService recommendationService;

    public RecommendationApiController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping
    public ResponseEntity<RecommendationBatchResponse> create(
            @CurrentMemberId Long memberId,
            @Valid @RequestBody CreateRecommendationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recommendationService.create(memberId, request));
    }

    @GetMapping
    public RecommendationPageResponse list(
            @CurrentMemberId Long memberId,
            @RequestParam(required = false) RecommendationMode mode,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return recommendationService.list(memberId, mode, from, to, page, size);
    }

    @GetMapping("/{id}")
    public RecommendationBatchResponse get(@CurrentMemberId Long memberId, @PathVariable Long id) {
        return recommendationService.get(memberId, id);
    }

    @PatchMapping("/{id}/memo")
    public RecommendationBatchResponse updateMemo(
            @CurrentMemberId Long memberId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateRecommendationMemoRequest request
    ) {
        return recommendationService.updateMemo(memberId, id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@CurrentMemberId Long memberId, @PathVariable Long id) {
        recommendationService.delete(memberId, id);
        return ResponseEntity.noContent().build();
    }
}
