package com.kraft.news.web.api.article;

import com.kraft.news.domain.article.ArticleCategory;
import com.kraft.news.domain.article.ArticleStatus;

import java.time.Instant;
import java.util.List;

public record ArticleResponse(
        Long id,
        Long authorId,
        String title,
        String slug,
        String summary,
        String bodyMd,
        ArticleCategory category,
        ArticleStatus status,
        String tistoryUrl,
        String naverUrl,
        Instant publishedAt,
        Instant createdAt,
        Instant updatedAt,
        List<String> tags
) {
}
