package com.kraft.lotto.service.qr;

public interface QrPayloadParser {
    ParsedQrTicket parse(String rawPayload);
}
