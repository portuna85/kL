package com.kraft.lotto.domain.purchase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseTicketRowRepository extends JpaRepository<PurchaseTicketRow, Long> {
    Page<PurchaseTicketRow> findAllBy(Pageable pageable);
}
