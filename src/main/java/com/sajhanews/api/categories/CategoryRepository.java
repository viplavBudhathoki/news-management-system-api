package com.sajhanews.api.categories;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category> findAllByOrderByNameEnAsc();
    boolean existsBySlugAndIdNot(String slug, Integer id);
    boolean existsBySlug(String slug);
}
