package com.kraft.lotto.service.qr;

import com.kraft.core.common.SixNumberSet;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 동행복권 로또6/45 QR 페이로드 파서.
 * <p>형식: {@code [URL?v=]RRRRm DDDDDDDDDDDD [m DDDDDDDDDDDD]...}
 * <p>RRRR = 4자리 회차, m뒤 12자리 = 2자리×6 게임 블록
 */
@Component
public class DefaultQrPayloadParser implements QrPayloadParser {

    private static final Pattern V_PARAM_PATTERN = Pattern.compile("(?:^|[?&])v=([^&]+)");
    private static final Pattern CORE_PATTERN = Pattern.compile("^(\\d{4})((?:m\\d{12})+).*");
    private static final Pattern BLOCK_PATTERN = Pattern.compile("m(\\d{12})");

    @Override
    public ParsedQrTicket parse(String rawPayload) {
        if (rawPayload == null || rawPayload.isBlank()) {
            throw new IllegalArgumentException("QR payload는 비어 있을 수 없습니다.");
        }

        String normalized = extractVPayload(rawPayload.trim());
        Matcher coreMatcher = CORE_PATTERN.matcher(normalized);
        if (!coreMatcher.matches()) {
            throw new IllegalArgumentException("QR payload 형식이 올바르지 않습니다.");
        }
        int roundNo = Integer.parseInt(coreMatcher.group(1));
        String blocksPart = coreMatcher.group(2);

        List<ParsedQrRow> rows = new ArrayList<>();
        Matcher blockMatcher = BLOCK_PATTERN.matcher(blocksPart);
        int idx = 0;
        while (blockMatcher.find()) {
            String block = blockMatcher.group(1);
            List<Integer> numbers = parseBlock(block);
            String rowLabel = String.valueOf((char) ('A' + idx));
            rows.add(new ParsedQrRow(rowLabel, numbers));
            idx++;
        }
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("QR payload에서 게임 블록을 찾을 수 없습니다.");
        }
        return new ParsedQrTicket(roundNo, rows);
    }

    private List<Integer> parseBlock(String block) {
        List<Integer> values = new ArrayList<>(6);
        for (int i = 0; i < block.length(); i += 2) {
            values.add(Integer.parseInt(block.substring(i, i + 2)));
        }
        return SixNumberSet.from(values).numbers();
    }

    private String extractVPayload(String rawPayload) {
        if (rawPayload.startsWith("http://") || rawPayload.startsWith("https://")) {
            URI uri = URI.create(rawPayload);
            String query = uri.getRawQuery();
            if (query == null) {
                throw new IllegalArgumentException("QR URL에 v 파라미터가 없습니다.");
            }
            Matcher m = V_PARAM_PATTERN.matcher(query);
            if (!m.find()) {
                throw new IllegalArgumentException("QR URL에 v 파라미터가 없습니다.");
            }
            return URLDecoder.decode(m.group(1), StandardCharsets.UTF_8);
        }
        return rawPayload;
    }
}
