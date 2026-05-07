package com.kraft.news.web.api.article;

import com.kraft.news.domain.article.ArticleCategory;
import com.kraft.news.domain.article.ArticleStatus;

import java.time.Instant;
import java.util.List;

public record ArticleSummaryResponse(
        Long id,
        String title,
        String slug,
        String summary,
        ArticleCategory category,
        ArticleStatus status,
        Instant publishedAt,
        List<String> tags
) {
}
