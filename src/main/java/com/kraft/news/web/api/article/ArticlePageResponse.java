package com.kraft.news.web.api.article;

import java.util.List;

public record ArticlePageResponse(
        List<ArticleSummaryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext
) {
}
