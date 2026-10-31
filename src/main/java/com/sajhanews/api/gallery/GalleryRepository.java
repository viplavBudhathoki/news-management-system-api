package com.sajhanews.api.gallery;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GalleryRepository extends JpaRepository<GalleryItem, Integer> {
    List<GalleryItem> findAllByOrderByIdDesc();
    Page<GalleryItem> findAllByOrderByIdDesc(Pageable pageable);
}
