package com.kraft.lotto.domain.recommendation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecommendationItemRepository extends JpaRepository<RecommendationItem, Long> {
    Page<RecommendationItem> findAllBy(Pageable pageable);
}
