package com.kraft.lotto.service.recommendation;

import com.kraft.lotto.domain.recommendation.RecommendationBatch;
import com.kraft.lotto.domain.recommendation.RecommendationBatchRepository;
import com.kraft.lotto.domain.recommendation.RecommendationItem;
import com.kraft.lotto.domain.recommendation.RecommendationMode;
import com.kraft.lotto.web.api.recommendation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService {

    private final RecommendationBatchRepository batchRepository;
    private final Map<RecommendationMode, RecommendationGenerator> generators;

    public RecommendationService(RecommendationBatchRepository batchRepository,
                                 QuickGenerator quick,
                                 ConstraintGenerator constraint,
                                 CoverageGenerator coverage) {
        this.batchRepository = batchRepository;
        this.generators = new EnumMap<>(RecommendationMode.class);
        this.generators.put(RecommendationMode.QUICK, quick);
        this.generators.put(RecommendationMode.CONSTRAINT, constraint);
        this.generators.put(RecommendationMode.COVERAGE, coverage);
    }

    @Transactional
    public RecommendationBatchResponse create(Long memberId, CreateRecommendationRequest request) {
        RecommendationGenerateCommand command = new RecommendationGenerateCommand(
                request.mode(),
                request.lines(),
                request.includeNumbers() == null ? List.of() : request.includeNumbers(),
                request.excludeNumbers() == null ? List.of() : request.excludeNumbers(),
                request.overlapLimit(),
                request.memo()
        );
        RecommendationGenerator generator = generators.get(command.mode());
        if (generator == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지원하지 않는 모드입니다.");
        }
        GeneratedRecommendations generated;
        try {
            generated = generator.generate(command);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        RecommendationBatch batch = new RecommendationBatch(memberId, command.mode(), command.lines(), command.memo());
        for (var s : generated.sets()) {
            batch.addItem(new RecommendationItem(s.numbers()));
        }
        RecommendationBatch saved = batchRepository.save(batch);
        return toDetailResponse(saved, generated.warning());
    }

    @Transactional(readOnly = true)
    public RecommendationPageResponse list(Long memberId, RecommendationMode mode, Instant from, Instant to,
                                            int page, int size) {
        if (page < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page는 0 이상이어야 합니다.");
        if (size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "size는 1~100 사이여야 합니다.");
        if (from != null && to != null && from.isAfter(to))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from은 to보다 늦을 수 없습니다.");

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<RecommendationBatch> result = batchRepository.search(memberId, mode, from, to, pageable);

        List<RecommendationBatchSummaryResponse> content = result.getContent().stream()
                .map(b -> new RecommendationBatchSummaryResponse(
                        b.getId(), b.getMode(), b.getRequestedLines(), b.getMemo(),
                        b.getCreatedAt(), b.getItems().size()))
                .toList();
        return new RecommendationPageResponse(
                content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.hasNext()
        );
    }

    @Transactional(readOnly = true)
    public RecommendationBatchResponse get(Long memberId, Long batchId) {
        return toDetailResponse(findOwned(memberId, batchId), null);
    }

    @Transactional
    public void delete(Long memberId, Long batchId) {
        batchRepository.delete(findOwned(memberId, batchId));
    }

    @Transactional
    public RecommendationBatchResponse updateMemo(Long memberId, Long batchId, UpdateRecommendationMemoRequest request) {
        RecommendationBatch batch = findOwned(memberId, batchId);
        batch.updateMemo(request.memo());
        return toDetailResponse(batch, null);
    }

    private RecommendationBatch findOwned(Long memberId, Long batchId) {
        return batchRepository.findByIdAndMemberId(batchId, memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "추천 배치를 찾을 수 없습니다."));
    }

    private RecommendationBatchResponse toDetailResponse(RecommendationBatch batch, String warning) {
        List<RecommendationItemResponse> items = batch.getItems().stream()
                .map(it -> new RecommendationItemResponse(it.getId(), it.getNumbers(), it.getSum(), it.getOddCount()))
                .toList();
        return new RecommendationBatchResponse(
                batch.getId(), batch.getMode(), batch.getRequestedLines(),
                batch.getMemo(), batch.getCreatedAt(), items, warning
        );
    }
}
