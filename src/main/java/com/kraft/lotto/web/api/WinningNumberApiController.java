package com.kraft.lotto.web.api;

import com.kraft.lotto.domain.winning.WinningNumber;
import com.kraft.lotto.service.winning.WinningNumberService;
import com.kraft.lotto.web.api.winning.WinningNumberResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lotto/winning-numbers")
public class WinningNumberApiController {

    private final WinningNumberService service;

    public WinningNumberApiController(WinningNumberService service) {
        this.service = service;
    }

    @GetMapping
    public WinningNumberResponse latest() {
        return toResponse(service.getLatest());
    }

    @GetMapping("/{round}")
    public WinningNumberResponse get(@PathVariable int round) {
        return toResponse(service.getByRound(round));
    }

    @PostMapping("/fetch")
    @PreAuthorize("hasRole('ADMIN')")
    public WinningNumberResponse fetch(@RequestParam int roundNo) {
        return toResponse(service.fetchAndSaveRoundWithSkipMetric(roundNo));
    }

    private WinningNumberResponse toResponse(WinningNumber w) {
        return new WinningNumberResponse(w.getRoundNo(), w.getNumbers(), w.getBonus(), w.getDrawnAt());
    }
}
