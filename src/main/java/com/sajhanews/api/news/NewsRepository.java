package com.sajhanews.api.news;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface NewsRepository extends JpaRepository<News, Integer> {

    @Query("""
        SELECT n FROM News n LEFT JOIN n.category c
        WHERE (:publishedOnly = false OR n.published = 1)
          AND (:categorySlug IS NULL OR c.slug = :categorySlug)
          AND (:isFeatured IS NULL OR n.isFeatured = :isFeatured)
          AND (:isBreaking IS NULL OR n.isBreaking = :isBreaking)
          AND (:search IS NULL OR
               LOWER(n.titleEn) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(n.titleNe) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(n.summaryEn) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(n.summaryNe) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(n.contentEn) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(n.contentNe) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY n.publishedAt DESC
        """)
    List<News> findFiltered(
        @Param("publishedOnly") boolean publishedOnly,
        @Param("categorySlug") String categorySlug,
        @Param("isFeatured") Integer isFeatured,
        @Param("isBreaking") Integer isBreaking,
        @Param("search") String search,
        Pageable pageable
    );
}
