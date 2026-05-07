package com.kraft.lotto.web.api.purchase;

import jakarta.validation.constraints.NotBlank;

public record CreatePurchaseTicketQrRequest(
        @NotBlank String rawPayload
) {
}
