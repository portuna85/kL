package com.kraft.lotto.domain.winning;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface WinningResultRepository extends JpaRepository<WinningResult, Long> {

    boolean existsBySourceTypeAndSourceIdAndRoundNo(WinningResultSourceType type, Long sourceId, int roundNo);

    @Query("""
            select wr.sourceId from WinningResult wr
            where wr.sourceType = :type and wr.roundNo = :round and wr.sourceId in :ids
            """)
    Set<Long> findExistingSourceIds(
            @Param("type") WinningResultSourceType type,
            @Param("round") int roundNo,
            @Param("ids") List<Long> ids
    );

    Page<WinningResult> findByRoundNoAndSourceType(int roundNo, WinningResultSourceType type, Pageable pageable);
    Page<WinningResult> findByRoundNo(int roundNo, Pageable pageable);
    Page<WinningResult> findBySourceType(WinningResultSourceType type, Pageable pageable);

    List<WinningResult> findByRoundNoAndSourceTypeAndSourceIdIn(
            int roundNo, WinningResultSourceType type, List<Long> ids);
}
