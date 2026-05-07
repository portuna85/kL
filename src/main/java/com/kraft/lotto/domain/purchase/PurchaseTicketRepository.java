package com.kraft.lotto.domain.purchase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PurchaseTicketRepository extends JpaRepository<PurchaseTicket, Long> {
    boolean existsByRawQrHash(String rawQrHash);
    Page<PurchaseTicket> findByMemberId(Long memberId, Pageable pageable);
    Optional<PurchaseTicket> findByIdAndMemberId(Long id, Long memberId);
}
