package com.kraft.lotto.domain.purchase;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_ticket", catalog = "kraft_lotto")
public class PurchaseTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "round_no", nullable = false)
    private int roundNo;

    @Column(name = "raw_qr_hash", nullable = false, length = 64, unique = true)
    private String rawQrHash;

    @Column(name = "raw_qr_cipher")
    private byte[] rawQrCipher;

    @Column(name = "key_id", nullable = false)
    private int keyId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PurchaseTicketSource source;

    @Column(name = "scanned_at", nullable = false)
    private Instant scannedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<PurchaseTicketRow> rows = new ArrayList<>();

    protected PurchaseTicket() {
    }

    public PurchaseTicket(Long memberId, int roundNo, String rawQrHash, byte[] rawQrCipher,
                          int keyId, PurchaseTicketSource source, Instant scannedAt) {
        this.memberId = memberId;
        this.roundNo = roundNo;
        this.rawQrHash = rawQrHash;
        this.rawQrCipher = rawQrCipher;
        this.keyId = keyId;
        this.source = source;
        this.scannedAt = scannedAt;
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

    public void addRow(PurchaseTicketRow row) {
        row.setTicket(this);
        this.rows.add(row);
    }

    public Long getId() { return id; }
    public Long getMemberId() { return memberId; }
    public int getRoundNo() { return roundNo; }
    public String getRawQrHash() { return rawQrHash; }
    public PurchaseTicketSource getSource() { return source; }
    public Instant getScannedAt() { return scannedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public List<PurchaseTicketRow> getRows() { return rows; }
}
