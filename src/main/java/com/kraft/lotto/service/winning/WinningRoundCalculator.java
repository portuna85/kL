package com.kraft.lotto.service.winning;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/**
 * 동행복권 로또6/45 회차 계산기.
 * <p>1회차 추첨일 = 2002-12-07 토요일.
 */
public final class WinningRoundCalculator {

    private static final LocalDate FIRST_DRAW_DATE = LocalDate.of(2002, 12, 7);

    private WinningRoundCalculator() {
    }

    public static int expectedRound(Instant now, ZoneId zoneId) {
        LocalDate today = now.atZone(zoneId).toLocalDate();
        long days = ChronoUnit.DAYS.between(FIRST_DRAW_DATE, today);
        long weeks = Math.max(days / 7, 0);
        return (int) weeks + 1;
    }
}
