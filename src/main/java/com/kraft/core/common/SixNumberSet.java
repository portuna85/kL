package com.kraft.core.common;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 로또 6번호 정규화 VO.
 * <p>항상 1~45 범위, 정확히 6개, 중복 없음, 오름차순 정렬 상태로 보관.
 * <p>추천번호·QR스캔·수동입력·당첨번호 모두 이 타입으로 합류시켜 비교한다.
 */
public final class SixNumberSet {

    private static final int REQUIRED_SIZE = 6;
    private static final int MIN_NUMBER = 1;
    private static final int MAX_NUMBER = 45;

    private final List<Integer> numbers;

    private SixNumberSet(List<Integer> normalized) {
        this.numbers = normalized;
    }

    public static SixNumberSet of(int... values) {
        if (values == null) {
            throw new IllegalArgumentException("번호 입력은 필수입니다.");
        }
        return from(Arrays.stream(values).boxed().toList());
    }

    public static SixNumberSet from(List<Integer> values) {
        if (values == null) {
            throw new IllegalArgumentException("번호 입력은 필수입니다.");
        }
        if (values.size() != REQUIRED_SIZE) {
            throw new IllegalArgumentException("번호는 정확히 6개여야 합니다.");
        }

        List<Integer> sorted = new ArrayList<>(values);
        Collections.sort(sorted);

        for (int i = 0; i < sorted.size(); i++) {
            int n = sorted.get(i);
            if (n < MIN_NUMBER || n > MAX_NUMBER) {
                throw new IllegalArgumentException("번호 범위는 1~45 입니다.");
            }
            if (i > 0 && Objects.equals(sorted.get(i - 1), n)) {
                throw new IllegalArgumentException("번호는 중복될 수 없습니다.");
            }
        }
        return new SixNumberSet(List.copyOf(sorted));
    }

    public List<Integer> numbers() {
        return numbers;
    }

    public int matchCount(SixNumberSet other) {
        int count = 0;
        for (int v : numbers) {
            if (other.numbers.contains(v)) {
                count++;
            }
        }
        return count;
    }

    public int sum() {
        return numbers.stream().mapToInt(Integer::intValue).sum();
    }

    public int oddCount() {
        return (int) numbers.stream().filter(n -> n % 2 == 1).count();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SixNumberSet that)) return false;
        return numbers.equals(that.numbers);
    }

    @Override
    public int hashCode() {
        return numbers.hashCode();
    }

    @Override
    public String toString() {
        return numbers.toString();
    }
}
