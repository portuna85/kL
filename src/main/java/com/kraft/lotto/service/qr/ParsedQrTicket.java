package com.kraft.lotto.service.qr;

import java.util.List;

public record ParsedQrTicket(int roundNo, List<ParsedQrRow> rows) {
}
