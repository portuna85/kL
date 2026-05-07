package com.kraft.lotto.service.winning;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record WinningNumberSnapshot(
        int roundNo,
        List<Integer> numbers,
        int bonus,
        LocalDate drawnAt,
        Instant fetchedAt
) {
}
