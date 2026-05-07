package com.kraft.news.domain.article;

import com.kraft.news.domain.tag.Tag;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "article", catalog = "kraft_news")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(nullable = false, unique = true, length = 320)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "body_md", nullable = false, columnDefinition = "MEDIUMTEXT")
    private String bodyMd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ArticleCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ArticleStatus status;

    @Column(name = "tistory_url", length = 500)
    private String tistoryUrl;

    @Column(name = "naver_url", length = 500)
    private String naverUrl;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "article_tag",
            catalog = "kraft_news",
            joinColumns = @JoinColumn(name = "article_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private final Set<Tag> tags = new HashSet<>();

    protected Article() {
    }

    public Article(Long authorId, String title, String slug, String summary,
                   String bodyMd, ArticleCategory category) {
        this.authorId = authorId;
        this.title = title;
        this.slug = slug;
        this.summary = summary;
        this.bodyMd = bodyMd;
        this.category = category;
        this.status = ArticleStatus.DRAFT;
    }

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public void update(String title, String summary, String bodyMd, ArticleCategory category) {
        this.title = title;
        this.summary = summary;
        this.bodyMd = bodyMd;
        this.category = category;
    }

    public void publish(String tistoryUrl, String naverUrl) {
        this.status = ArticleStatus.PUBLISHED;
        this.tistoryUrl = tistoryUrl;
        this.naverUrl = naverUrl;
        this.publishedAt = Instant.now();
    }

    public void archive() {
        this.status = ArticleStatus.ARCHIVED;
    }

    public void replaceTags(Set<Tag> newTags) {
        this.tags.clear();
        this.tags.addAll(newTags);
    }

    public Long getId() { return id; }
    public Long getAuthorId() { return authorId; }
    public String getTitle() { return title; }
    public String getSlug() { return slug; }
    public String getSummary() { return summary; }
    public String getBodyMd() { return bodyMd; }
    public ArticleCategory getCategory() { return category; }
    public ArticleStatus getStatus() { return status; }
    public String getTistoryUrl() { return tistoryUrl; }
    public String getNaverUrl() { return naverUrl; }
    public Instant getPublishedAt() { return publishedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Set<Tag> getTags() { return tags; }
}
