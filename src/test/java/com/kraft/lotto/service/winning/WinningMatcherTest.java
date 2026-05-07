package com.kraft.lotto.service.winning;

import com.kraft.core.common.SixNumberSet;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WinningMatcherTest {

    private final WinningMatcher matcher = new WinningMatcher();

    @Test
    void 일등_6개_일치() {
        var outcome = matcher.match(
                SixNumberSet.of(1, 2, 3, 4, 5, 6),
                SixNumberSet.of(1, 2, 3, 4, 5, 6),
                7);
        assertThat(outcome.matchCount()).isEqualTo(6);
        assertThat(outcome.rank()).isEqualTo(1);
    }

    @Test
    void 이등_5개일치_보너스() {
        var outcome = matcher.match(
                SixNumberSet.of(1, 2, 3, 4, 5, 7),
                SixNumberSet.of(1, 2, 3, 4, 5, 6),
                7);
        assertThat(outcome.matchCount()).isEqualTo(5);
        assertThat(outcome.bonusMatch()).isTrue();
        assertThat(outcome.rank()).isEqualTo(2);
    }

    @Test
    void 삼등_5개일치_보너스X() {
        var outcome = matcher.match(
                SixNumberSet.of(1, 2, 3, 4, 5, 8),
                SixNumberSet.of(1, 2, 3, 4, 5, 6),
                7);
        assertThat(outcome.rank()).isEqualTo(3);
    }

    @Test
    void 사등_4개일치() {
        var outcome = matcher.match(
                SixNumberSet.of(1, 2, 3, 4, 10, 11),
                SixNumberSet.of(1, 2, 3, 4, 5, 6),
                7);
        assertThat(outcome.rank()).isEqualTo(4);
    }

    @Test
    void 오등_3개일치() {
        var outcome = matcher.match(
                SixNumberSet.of(1, 2, 3, 10, 11, 12),
                SixNumberSet.of(1, 2, 3, 4, 5, 6),
                7);
        assertThat(outcome.rank()).isEqualTo(5);
    }

    @Test
    void 낙첨() {
        var outcome = matcher.match(
                SixNumberSet.of(10, 11, 12, 13, 14, 15),
                SixNumberSet.of(1, 2, 3, 4, 5, 6),
                7);
        assertThat(outcome.rank()).isNull();
    }
}
