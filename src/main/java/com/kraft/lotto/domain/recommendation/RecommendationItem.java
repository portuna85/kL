package com.kraft.lotto.domain.recommendation;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "recommendation_item", catalog = "kraft_lotto")
public class RecommendationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private RecommendationBatch batch;

    @Column(nullable = false) private int n1;
    @Column(nullable = false) private int n2;
    @Column(nullable = false) private int n3;
    @Column(nullable = false) private int n4;
    @Column(nullable = false) private int n5;
    @Column(nullable = false) private int n6;

    @Column(nullable = false) private int sum;

    @Column(name = "odd_count", nullable = false)
    private int oddCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected RecommendationItem() {
    }

    public RecommendationItem(List<Integer> numbers) {
        if (numbers == null || numbers.size() != 6) {
            throw new IllegalArgumentException("번호는 6개여야 합니다.");
        }
        this.n1 = numbers.get(0);
        this.n2 = numbers.get(1);
        this.n3 = numbers.get(2);
        this.n4 = numbers.get(3);
        this.n5 = numbers.get(4);
        this.n6 = numbers.get(5);
        this.sum = numbers.stream().mapToInt(Integer::intValue).sum();
        this.oddCount = (int) numbers.stream().filter(n -> n % 2 == 1).count();
    }

    @PrePersist
    void prePersist() {
        this.createdAt = Instant.now();
    }

    void setBatch(RecommendationBatch batch) {
        this.batch = batch;
    }

    public Long getId() { return id; }
    public List<Integer> getNumbers() { return List.of(n1, n2, n3, n4, n5, n6); }
    public int getSum() { return sum; }
    public int getOddCount() { return oddCount; }
    public Instant getCreatedAt() { return createdAt; }
}
