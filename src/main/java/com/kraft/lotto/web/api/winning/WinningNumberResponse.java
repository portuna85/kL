package com.kraft.lotto.web.api.winning;

import java.time.LocalDate;
import java.util.List;

public record WinningNumberResponse(
        int roundNo,
        List<Integer> numbers,
        int bonus,
        LocalDate drawnAt
) {
}
