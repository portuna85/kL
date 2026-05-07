package com.kraft.lotto.service.qr;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultQrPayloadParserTest {

    private final DefaultQrPayloadParser parser = new DefaultQrPayloadParser();

    @Test
    void URL_단일게임_파싱() {
        // round=699, A행 = 4 5 15 21 30 31
        ParsedQrTicket ticket = parser.parse("https://m.dhlottery.co.kr/qr.do?method=winQr&v=0699m040515213031");
        assertThat(ticket.roundNo()).isEqualTo(699);
        assertThat(ticket.rows()).hasSize(1);
        assertThat(ticket.rows().get(0).rowLabel()).isEqualTo("A");
        assertThat(ticket.rows().get(0).numbers()).containsExactly(4, 5, 15, 21, 30, 31);
    }

    @Test
    void Raw_복수게임_파싱() {
        // round=1194, 5게임
        ParsedQrTicket ticket = parser.parse(
                "1194m012728323740m041120263537m111619222936m060814213037m182427333743");
        assertThat(ticket.roundNo()).isEqualTo(1194);
        assertThat(ticket.rows()).hasSize(5);
        assertThat(ticket.rows().get(0).rowLabel()).isEqualTo("A");
        assertThat(ticket.rows().get(4).rowLabel()).isEqualTo("E");
    }

    @Test
    void 빈_입력_예외() {
        assertThatThrownBy(() -> parser.parse(""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 잘못된_형식_예외() {
        assertThatThrownBy(() -> parser.parse("garbage-data"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
