package com.kraft.lotto.service.winning;

import com.kraft.core.common.SixNumberSet;

public class WinningMatcher {

    public record MatchOutcome(int matchCount, boolean bonusMatch, Integer rank) {
    }

    public MatchOutcome match(SixNumberSet target, SixNumberSet winningNumbers, int bonusNumber) {
        int matchCount = target.matchCount(winningNumbers);
        boolean bonusMatch = target.numbers().contains(bonusNumber);
        return new MatchOutcome(matchCount, bonusMatch, computeRank(matchCount, bonusMatch));
    }

    private Integer computeRank(int matchCount, boolean bonusMatch) {
        if (matchCount == 6) return 1;
        if (matchCount == 5 && bonusMatch) return 2;
        if (matchCount == 5) return 3;
        if (matchCount == 4) return 4;
        if (matchCount == 3) return 5;
        return null;
    }
}
