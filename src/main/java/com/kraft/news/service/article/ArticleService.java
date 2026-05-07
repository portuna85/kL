package com.kraft.news.service.article;

import com.kraft.core.common.error.DuplicateResourceException;
import com.kraft.news.domain.article.*;
import com.kraft.news.domain.tag.Tag;
import com.kraft.news.domain.tag.TagRepository;
import com.kraft.news.web.api.article.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final TagRepository tagRepository;
    private final SlugGenerator slugGenerator;

    public ArticleService(ArticleRepository articleRepository,
                          TagRepository tagRepository,
                          SlugGenerator slugGenerator) {
        this.articleRepository = articleRepository;
        this.tagRepository = tagRepository;
        this.slugGenerator = slugGenerator;
    }

    @Transactional
    public ArticleResponse create(Long authorId, CreateArticleRequest request) {
        String slug = ensureUniqueSlug(slugGenerator.generate(request.title()));
        Article article = new Article(
                authorId, request.title(), slug, request.summary(),
                request.bodyMd(), request.category()
        );
        applyTags(article, request.tags());
        return toResponse(articleRepository.save(article));
    }

    @Transactional(readOnly = true)
    public ArticlePageResponse list(ArticleStatus status, ArticleCategory category, String tag,
                                    int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page/size가 올바르지 않습니다.");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishedAt", "createdAt"));
        Page<Article> result = articleRepository.search(status, category, tag, pageable);
        List<ArticleSummaryResponse> content = result.getContent().stream()
                .map(this::toSummaryResponse).toList();
        return new ArticlePageResponse(
                content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.hasNext()
        );
    }

    @Transactional(readOnly = true)
    public ArticleResponse getBySlug(String slug) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "기사를 찾을 수 없습니다."));
        return toResponse(article);
    }

    @Transactional
    public ArticleResponse update(Long articleId, UpdateArticleRequest request) {
        Article article = findById(articleId);
        article.update(request.title(), request.summary(), request.bodyMd(), request.category());
        applyTags(article, request.tags());
        return toResponse(article);
    }

    @Transactional
    public ArticleResponse publish(Long articleId, PublishArticleRequest request) {
        Article article = findById(articleId);
        article.publish(request.tistoryUrl(), request.naverUrl());
        return toResponse(article);
    }

    @Transactional
    public void archive(Long articleId) {
        findById(articleId).archive();
    }

    private Article findById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "기사를 찾을 수 없습니다."));
    }

    private String ensureUniqueSlug(String base) {
        if (!articleRepository.existsBySlug(base)) {
            return base;
        }
        for (int i = 2; i < 1000; i++) {
            String candidate = base + "-" + i;
            if (!articleRepository.existsBySlug(candidate)) {
                return candidate;
            }
        }
        throw new DuplicateResourceException("슬러그 충돌이 너무 많습니다: " + base);
    }

    private void applyTags(Article article, List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            article.replaceTags(Set.of());
            return;
        }
        List<String> distinct = tagNames.stream().map(String::trim)
                .filter(s -> !s.isBlank()).distinct().toList();
        List<Tag> existing = tagRepository.findByNameIn(distinct);
        Map<String, Tag> byName = existing.stream().collect(Collectors.toMap(Tag::getName, Function.identity()));
        Set<Tag> resolved = new HashSet<>(existing);
        for (String name : distinct) {
            if (!byName.containsKey(name)) {
                resolved.add(tagRepository.save(new Tag(name)));
            }
        }
        article.replaceTags(resolved);
    }

    private ArticleResponse toResponse(Article a) {
        return new ArticleResponse(
                a.getId(), a.getAuthorId(), a.getTitle(), a.getSlug(),
                a.getSummary(), a.getBodyMd(), a.getCategory(), a.getStatus(),
                a.getTistoryUrl(), a.getNaverUrl(), a.getPublishedAt(),
                a.getCreatedAt(), a.getUpdatedAt(),
                a.getTags().stream().map(Tag::getName).sorted().toList()
        );
    }

    private ArticleSummaryResponse toSummaryResponse(Article a) {
        return new ArticleSummaryResponse(
                a.getId(), a.getTitle(), a.getSlug(), a.getSummary(),
                a.getCategory(), a.getStatus(), a.getPublishedAt(),
                a.getTags().stream().map(Tag::getName).sorted().toList()
        );
    }
}
