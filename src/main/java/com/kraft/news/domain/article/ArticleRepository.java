package com.kraft.news.domain.article;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    Optional<Article> findBySlug(String slug);
    boolean existsBySlug(String slug);

    @Query("""
            select a from Article a
            where (:status   is null or a.status   = :status)
              and (:category is null or a.category = :category)
              and (:tagName  is null or :tagName in (select t.name from a.tags t))
            """)
    Page<Article> search(
            @Param("status")   ArticleStatus status,
            @Param("category") ArticleCategory category,
            @Param("tagName")  String tagName,
            Pageable pageable
    );
}
