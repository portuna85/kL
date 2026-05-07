package com.kraft.lotto.domain.recommendation;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recommendation_batch", catalog = "kraft_lotto")
public class RecommendationBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RecommendationMode mode;

    @Column(name = "requested_lines", nullable = false)
    private int requestedLines;

    @Column(length = 200)
    private String memo;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "batch", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<RecommendationItem> items = new ArrayList<>();

    protected RecommendationBatch() {
    }

    public RecommendationBatch(Long memberId, RecommendationMode mode, int requestedLines, String memo) {
        this.memberId = memberId;
        this.mode = mode;
        this.requestedLines = requestedLines;
        this.memo = memo;
    }

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public void addItem(RecommendationItem item) {
        item.setBatch(this);
        this.items.add(item);
    }

    public void updateMemo(String memo) {
        this.memo = memo;
    }

    public Long getId() { return id; }
    public Long getMemberId() { return memberId; }
    public RecommendationMode getMode() { return mode; }
    public int getRequestedLines() { return requestedLines; }
    public String getMemo() { return memo; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<RecommendationItem> getItems() { return items; }
}
