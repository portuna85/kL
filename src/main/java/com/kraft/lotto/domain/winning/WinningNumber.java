package com.kraft.lotto.domain.winning;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "winning_number", catalog = "kraft_lotto")
public class WinningNumber {

    @Id
    @Column(name = "round_no") // INT (V7 마이그레이션으로 SMALLINT UNSIGNED → INT 변경)
    private Integer roundNo;

    @Column(nullable = false) private int n1;
    @Column(nullable = false) private int n2;
    @Column(nullable = false) private int n3;
    @Column(nullable = false) private int n4;
    @Column(nullable = false) private int n5;
    @Column(nullable = false) private int n6;

    @Column(nullable = false)
    private int bonus;

    @Column(name = "drawn_at", nullable = false)
    private LocalDate drawnAt;

    @Column(name = "fetched_at", nullable = false)
    private Instant fetchedAt;

    protected WinningNumber() {
    }

    public WinningNumber(int roundNo, List<Integer> numbers, int bonus, LocalDate drawnAt, Instant fetchedAt) {
        if (numbers == null || numbers.size() != 6) {
            throw new IllegalArgumentException("당첨번호는 6개여야 합니다.");
        }
        this.roundNo = roundNo;
        this.n1 = numbers.get(0);
        this.n2 = numbers.get(1);
        this.n3 = numbers.get(2);
        this.n4 = numbers.get(3);
        this.n5 = numbers.get(4);
        this.n6 = numbers.get(5);
        this.bonus = bonus;
        this.drawnAt = drawnAt;
        this.fetchedAt = fetchedAt;
    }

    public Integer getRoundNo() { return roundNo; }
    public List<Integer> getNumbers() { return List.of(n1, n2, n3, n4, n5, n6); }
    public int getBonus() { return bonus; }
    public LocalDate getDrawnAt() { return drawnAt; }
    public Instant getFetchedAt() { return fetchedAt; }
}
