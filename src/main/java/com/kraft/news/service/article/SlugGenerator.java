package com.kraft.news.service.article;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;

/**
 * 한글/영문 혼합 제목에서 URL-safe 슬러그를 생성한다.
 * <p>한글 문자는 그대로 유지하고, 공백·구두점은 하이픈으로 치환한다.
 */
@Component
public class SlugGenerator {

    private static final int MAX_LENGTH = 200;

    public String generate(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("제목은 비어 있을 수 없습니다.");
        }
        String normalized = Normalizer.normalize(title.trim(), Normalizer.Form.NFC);
        String lower = normalized.toLowerCase(Locale.ROOT);
        // 한글·영숫자만 유지 — 그 외는 하이픈
        String slug = lower
                .replaceAll("[^\\p{IsHangul}a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (slug.isEmpty()) {
            slug = "untitled";
        }
        if (slug.length() > MAX_LENGTH) {
            slug = slug.substring(0, MAX_LENGTH);
        }
        return slug;
    }
}
