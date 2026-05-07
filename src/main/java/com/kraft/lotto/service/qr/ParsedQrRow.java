package com.kraft.lotto.service.qr;

import java.util.List;

public record ParsedQrRow(String rowLabel, List<Integer> numbers) {
}
