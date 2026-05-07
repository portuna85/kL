package com.kraft.lotto.web.api.purchase;

import java.util.List;

public record PurchaseTicketPageResponse(
        List<PurchaseTicketResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext
) {
}
