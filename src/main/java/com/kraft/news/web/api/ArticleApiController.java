package com.kraft.news.web.api;

import com.kraft.core.web.auth.CurrentMemberId;
import com.kraft.news.domain.article.ArticleCategory;
import com.kraft.news.domain.article.ArticleStatus;
import com.kraft.news.service.article.ArticleService;
import com.kraft.news.web.api.article.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/news/articles")
public class ArticleApiController {

    private final ArticleService articleService;

    public ArticleApiController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ArticleResponse> create(
            @CurrentMemberId Long memberId,
            @Valid @RequestBody CreateArticleRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(articleService.create(memberId, request));
    }

    @GetMapping
    public ArticlePageResponse list(
            @RequestParam(required = false) ArticleStatus status,
            @RequestParam(required = false) ArticleCategory category,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        // 미인증 사용자에게는 PUBLISHED만 노출
        ArticleStatus effective = status != null ? status : ArticleStatus.PUBLISHED;
        return articleService.list(effective, category, tag, page, size);
    }

    @GetMapping("/{slug}")
    public ArticleResponse getBySlug(@PathVariable String slug) {
        return articleService.getBySlug(slug);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody UpdateArticleRequest request) {
        return articleService.update(id, request);
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse publish(@PathVariable Long id, @Valid @RequestBody PublishArticleRequest request) {
        return articleService.publish(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        articleService.archive(id);
        return ResponseEntity.noContent().build();
    }
}
