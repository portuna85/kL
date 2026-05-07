package com.kraft.lotto.web.api.purchase;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePurchaseTicketManualRequest(
        @NotNull @Min(1) Integer roundNo,
        @NotEmpty @Size(max = 5) @Valid List<Row> rows
) {
    public record Row(
            @NotNull String label,
            @NotEmpty @Size(min = 6, max = 6) List<Integer> numbers
    ) {
    }
}
