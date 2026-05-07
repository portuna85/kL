package com.kraft.news.web.api.article;

import com.kraft.news.domain.article.ArticleCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateArticleRequest(
        @NotBlank @Size(max = 300) String title,
        @Size(max = 1000) String summary,
        @NotBlank String bodyMd,
        @NotNull ArticleCategory category,
        @Size(max = 20) List<@NotBlank String> tags
) {
}
