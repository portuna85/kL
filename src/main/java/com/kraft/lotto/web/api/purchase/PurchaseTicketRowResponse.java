package com.kraft.lotto.web.api.purchase;

import java.util.List;

public record PurchaseTicketRowResponse(
        Long id,
        String rowLabel,
        List<Integer> numbers
) {
}
