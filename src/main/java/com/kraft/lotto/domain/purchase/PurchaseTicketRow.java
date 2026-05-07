package com.kraft.lotto.domain.purchase;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "purchase_ticket_row", catalog = "kraft_lotto")
public class PurchaseTicketRow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private PurchaseTicket ticket;

    @Column(name = "row_label", nullable = false, length = 1)
    private String rowLabel;

    @Column(nullable = false) private int n1;
    @Column(nullable = false) private int n2;
    @Column(nullable = false) private int n3;
    @Column(nullable = false) private int n4;
    @Column(nullable = false) private int n5;
    @Column(nullable = false) private int n6;

    protected PurchaseTicketRow() {
    }

    public PurchaseTicketRow(String rowLabel, List<Integer> numbers) {
        if (numbers == null || numbers.size() != 6) {
            throw new IllegalArgumentException("번호는 6개여야 합니다.");
        }
        this.rowLabel = rowLabel;
        this.n1 = numbers.get(0);
        this.n2 = numbers.get(1);
        this.n3 = numbers.get(2);
        this.n4 = numbers.get(3);
        this.n5 = numbers.get(4);
        this.n6 = numbers.get(5);
    }

    void setTicket(PurchaseTicket ticket) {
        this.ticket = ticket;
    }

    public Long getId() { return id; }
    public String getRowLabel() { return rowLabel; }
    public List<Integer> getNumbers() { return List.of(n1, n2, n3, n4, n5, n6); }
}
