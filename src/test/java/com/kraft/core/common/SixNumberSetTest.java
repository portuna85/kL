package com.kraft.core.common;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SixNumberSetTest {

    @Test
    void 정렬되어_저장된다() {
        SixNumberSet set = SixNumberSet.of(45, 1, 23, 7, 30, 14);
        assertThat(set.numbers()).containsExactly(1, 7, 14, 23, 30, 45);
    }

    @Test
    void 합계_및_홀수_개수_계산() {
        SixNumberSet set = SixNumberSet.of(1, 2, 3, 4, 5, 6);
        assertThat(set.sum()).isEqualTo(21);
        assertThat(set.oddCount()).isEqualTo(3);
    }

    @Test
    void 일치_개수_비교() {
        SixNumberSet a = SixNumberSet.of(1, 2, 3, 4, 5, 6);
        SixNumberSet b = SixNumberSet.of(1, 2, 3, 10, 20, 30);
        assertThat(a.matchCount(b)).isEqualTo(3);
    }

    @Test
    void 개수_부족시_예외() {
        assertThatThrownBy(() -> SixNumberSet.from(List.of(1, 2, 3, 4, 5)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("6개");
    }

    @Test
    void 범위_초과시_예외() {
        assertThatThrownBy(() -> SixNumberSet.of(1, 2, 3, 4, 5, 46))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1~45");
    }

    @Test
    void 중복시_예외() {
        assertThatThrownBy(() -> SixNumberSet.of(1, 2, 3, 4, 5, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("중복");
    }
}
