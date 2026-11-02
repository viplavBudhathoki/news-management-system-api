package com.sajhanews.api.gallery;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GalleryPhotoRepository extends JpaRepository<GalleryPhoto, Integer> {
    List<GalleryPhoto> findByGalleryIdOrderByIdAsc(Integer galleryId);
}
