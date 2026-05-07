package com.kraft.lotto.web.api.purchase;

import com.kraft.lotto.domain.purchase.PurchaseTicketSource;

import java.time.Instant;
import java.util.List;

public record PurchaseTicketResponse(
        Long id,
        int roundNo,
        PurchaseTicketSource source,
        Instant scannedAt,
        List<PurchaseTicketRowResponse> rows
) {
}
