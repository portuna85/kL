package com.kraft.core.common.logging;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 로그 출력 시 민감 정보를 자동 마스킹.
 * <p>대상: Bearer 토큰 / password JSON 필드 / rawPayload(QR) / 이메일.
 */
public class LogMaskingConverter extends ClassicConverter {

    private static final Pattern BEARER_PATTERN =
            Pattern.compile("(?i)(Authorization\\s*:\\s*Bearer\\s+)([A-Za-z0-9._\\-+/=]+)");
    private static final Pattern PASSWORD_JSON_PATTERN =
            Pattern.compile("(?i)(\"password\"\\s*:\\s*\")([^\"]*)(\")");
    private static final Pattern RAW_QR_JSON_PATTERN =
            Pattern.compile("(?i)(\"rawPayload\"\\s*:\\s*\")([^\"]*)(\")");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("\\b([A-Za-z0-9._%+-]{1,64})@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})\\b");

    @Override
    public String convert(ILoggingEvent event) {
        String message = event.getFormattedMessage();
        if (message == null || message.isBlank()) {
            return message;
        }
        String masked = maskBearer(message);
        masked = maskJsonField(masked, PASSWORD_JSON_PATTERN);
        masked = maskJsonField(masked, RAW_QR_JSON_PATTERN);
        masked = maskEmail(masked);
        return masked;
    }

    private String maskBearer(String input) {
        Matcher m = BEARER_PATTERN.matcher(input);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + "***"));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private String maskJsonField(String input, Pattern pattern) {
        Matcher m = pattern.matcher(input);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String value = m.group(1) + "***" + m.group(3);
            m.appendReplacement(sb, Matcher.quoteReplacement(value));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private String maskEmail(String input) {
        Matcher m = EMAIL_PATTERN.matcher(input);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String local = m.group(1);
            String domain = m.group(2);
            String maskedLocal = local.length() <= 2 ? "**" : local.substring(0, 2) + "***";
            m.appendReplacement(sb, Matcher.quoteReplacement(maskedLocal + "@" + domain));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
