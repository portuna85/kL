package com.kraft.lotto.domain.winning;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "winning_result", catalog = "kraft_lotto")
public class WinningResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 20)
    private WinningResultSourceType sourceType;

    @Column(name = "source_id", nullable = false)
    private Long sourceId;

    @Column(name = "round_no", nullable = false)
    private int roundNo;

    @Column(name = "match_count", nullable = false)
    private int matchCount;

    @Column(name = "bonus_match", nullable = false)
    private boolean bonusMatch;

    @Column(name = "rank_no")
    private Integer rankNo;

    @Column(name = "computed_at", nullable = false)
    private Instant computedAt;

    protected WinningResult() {
    }

    public WinningResult(WinningResultSourceType sourceType, Long sourceId, int roundNo,
                         int matchCount, boolean bonusMatch, Integer rankNo) {
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.roundNo = roundNo;
        this.matchCount = matchCount;
        this.bonusMatch = bonusMatch;
        this.rankNo = rankNo;
    }

    @PrePersist
    void prePersist() {
        this.computedAt = Instant.now();
    }

    public Long getId() { return id; }
    public WinningResultSourceType getSourceType() { return sourceType; }
    public Long getSourceId() { return sourceId; }
    public int getRoundNo() { return roundNo; }
    public int getMatchCount() { return matchCount; }
    public boolean isBonusMatch() { return bonusMatch; }
    public Integer getRankNo() { return rankNo; }
    public Instant getComputedAt() { return computedAt; }
}
