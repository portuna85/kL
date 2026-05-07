package com.kraft.lotto.service.winning;

public interface WinningNumberFetcher {
    WinningNumberSnapshot fetchByRound(int roundNo);
}
