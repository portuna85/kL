package com.kraft.lotto.domain.recommendation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface RecommendationBatchRepository extends JpaRepository<RecommendationBatch, Long> {

    Optional<RecommendationBatch> findByIdAndMemberId(Long id, Long memberId);

    @Query("""
            select b from RecommendationBatch b
            where b.memberId = :memberId
              and (:mode is null or b.mode = :mode)
              and (:from is null or b.createdAt >= :from)
              and (:to   is null or b.createdAt <= :to)
            """)
    Page<RecommendationBatch> search(
            @Param("memberId") Long memberId,
            @Param("mode") RecommendationMode mode,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );
}
