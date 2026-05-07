-- ====================================================================
-- Kraft News: 기사 · 태그 · 다대다 매핑
-- ====================================================================

CREATE TABLE kraft_news.article (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    author_id     BIGINT       NOT NULL,
    title         VARCHAR(300) NOT NULL,
    slug          VARCHAR(320) NOT NULL,
    summary       TEXT         NULL,
    body_md       MEDIUMTEXT   NOT NULL,
    category      VARCHAR(50)  NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    tistory_url   VARCHAR(500) NULL,
    naver_url     VARCHAR(500) NULL,
    published_at  DATETIME(6)  NULL,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_article_slug UNIQUE (slug)
);

CREATE INDEX idx_article_status_published ON kraft_news.article (status, published_at DESC);
CREATE INDEX idx_article_category         ON kraft_news.article (category);
CREATE INDEX idx_article_author           ON kraft_news.article (author_id);

CREATE TABLE kraft_news.tag (
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tag_name UNIQUE (name)
);

CREATE TABLE kraft_news.article_tag (
    article_id BIGINT NOT NULL,
    tag_id     BIGINT NOT NULL,
    PRIMARY KEY (article_id, tag_id),
    CONSTRAINT fk_article_tag_article
        FOREIGN KEY (article_id) REFERENCES kraft_news.article (id) ON DELETE CASCADE,
    CONSTRAINT fk_article_tag_tag
        FOREIGN KEY (tag_id) REFERENCES kraft_news.tag (id) ON DELETE CASCADE
);

CREATE INDEX idx_article_tag_tag ON kraft_news.article_tag (tag_id);

