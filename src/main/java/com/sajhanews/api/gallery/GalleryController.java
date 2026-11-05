package com.sajhanews.api.gallery;

import com.sajhanews.api.helpers.FileStorageHelper;
import com.sajhanews.api.helpers.JwtHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gallery")
public class GalleryController {

    private final GalleryRepository galleryRepository;
    private final GalleryPhotoRepository photoRepository;
    private final JwtHelper jwtHelper;
    private final FileStorageHelper fileStorage;

    public GalleryController(
            GalleryRepository galleryRepository,
            GalleryPhotoRepository photoRepository,
            JwtHelper jwtHelper,
            FileStorageHelper fileStorage) {
        this.galleryRepository = galleryRepository;
        this.photoRepository = photoRepository;
        this.jwtHelper = jwtHelper;
        this.fileStorage = fileStorage;
    }

    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "limit", defaultValue = "9") Integer limit) {

        if (page == null) {
            return ResponseEntity.ok(galleryRepository.findAllByOrderByIdDesc());
        }

        int safePage = Math.max(1, page);
        int safeLimit = Math.max(1, Math.min(limit, 50));
        Page<GalleryItem> result = galleryRepository.findAllByOrderByIdDesc(
                PageRequest.of(safePage - 1, safeLimit)
        );

        return ResponseEntity.ok(Map.of(
                "items", result.getContent(),
                "total", result.getTotalElements(),
                "page", safePage,
                "limit", safeLimit,
                "total_pages", Math.max(1, result.getTotalPages())
        ));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Map<String, Object>> save(
            HttpServletRequest request,
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam(value = "title_en", defaultValue = "") String titleEn,
            @RequestParam(value = "title_ne", defaultValue = "") String titleNe,
            @RequestParam(value = "alt_text_en", defaultValue = "") String altTextEn,
            @RequestParam(value = "alt_text_ne", defaultValue = "") String altTextNe,
            @RequestParam(value = "images", required = false) List<MultipartFile> imageFiles,
            @RequestParam(value = "image_url", required = false) MultipartFile singleFile) {

        jwtHelper.requireAuth(request);

        List<MultipartFile> uploads = new ArrayList<>();
        if (imageFiles != null) {
            for (MultipartFile f : imageFiles) {
                if (f != null && !f.isEmpty()) uploads.add(f);
            }
        }
        if (singleFile != null && !singleFile.isEmpty()) {
            uploads.add(singleFile);
        }

        if (titleEn.isBlank() && titleNe.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please provide a gallery topic title.");
        }

        GalleryItem item;
        boolean isEdit = id != null;
        if (isEdit) {
            item = galleryRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gallery item not found."));
        } else {
            if (uploads.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please select at least one photo to upload.");
            }
            item = new GalleryItem();
        }

        item.setTitleEn(titleEn.trim());
        item.setTitleNe(titleNe.trim().isEmpty() ? titleEn.trim() : titleNe.trim());
        item.setAltTextEn(altTextEn.trim());
        item.setAltTextNe(altTextNe.trim());

        List<String> savedPaths = new ArrayList<>();
        for (MultipartFile file : uploads) {
            savedPaths.add(fileStorage.saveImage(file, "gallery", "gallery", false));
        }

        if ((item.getImageUrl() == null || item.getImageUrl().isBlank()) && !savedPaths.isEmpty()) {
            item.setImageUrl(savedPaths.get(0));
        }

        GalleryItem saved = galleryRepository.save(item);

        // Ensure legacy single cover photo is also tracked in gallery_photos when adding new photos on edit
        if (isEdit && !savedPaths.isEmpty()) {
            List<GalleryPhoto> existing = photoRepository.findByGalleryIdOrderByIdAsc(saved.getId());
            if (existing.isEmpty() && saved.getImageUrl() != null && !saved.getImageUrl().isBlank()) {
                GalleryPhoto coverPhoto = new GalleryPhoto();
                coverPhoto.setGalleryId(saved.getId());
                coverPhoto.setImageUrl(saved.getImageUrl());
                photoRepository.save(coverPhoto);
            }
        }

        for (String path : savedPaths) {
            GalleryPhoto photo = new GalleryPhoto();
            photo.setGalleryId(saved.getId());
            photo.setImageUrl(path);
            photoRepository.save(photo);
        }

        GalleryItem refreshed = galleryRepository.findById(saved.getId()).orElse(saved);

        return ResponseEntity.ok(Map.of(
                "message", isEdit ? "Gallery topic updated successfully." : "Photos uploaded successfully.",
                "id", refreshed.getId(),
                "image", refreshed
        ));
    }

    @DeleteMapping("/{id}/photos/{photoId}")
    @Transactional
    public ResponseEntity<Map<String, String>> deleteSinglePhoto(
            HttpServletRequest request,
            @PathVariable Integer id,
            @PathVariable Integer photoId) {
        jwtHelper.requireAuth(request);

        GalleryItem item = galleryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gallery topic not found."));
        GalleryPhoto photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found."));

        if (!id.equals(photo.getGalleryId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo does not belong to this topic.");
        }

        List<GalleryPhoto> remaining = photoRepository.findByGalleryIdOrderByIdAsc(id);
        if (remaining.size() <= 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A topic must keep at least 1 photo. Delete the topic instead.");
        }

        String deletedPath = photo.getImageUrl();
        photoRepository.delete(photo);
        fileStorage.deleteFile(deletedPath);

        if (deletedPath.equals(item.getImageUrl())) {
            remaining.stream()
                    .filter(p -> !p.getId().equals(photoId))
                    .findFirst()
                    .ifPresent(next -> {
                        item.setImageUrl(next.getImageUrl());
                        galleryRepository.save(item);
                    });
        }

        return ResponseEntity.ok(Map.of("message", "Photo removed successfully."));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Map<String, String>> delete(
            HttpServletRequest request,
            @PathVariable Integer id) {
        jwtHelper.requireAuth(request);

        galleryRepository.findById(id).ifPresent(item -> {
            List<GalleryPhoto> photos = photoRepository.findByGalleryIdOrderByIdAsc(id);
            for (GalleryPhoto photo : photos) {
                fileStorage.deleteFile(photo.getImageUrl());
            }
            fileStorage.deleteFile(item.getImageUrl());
            photoRepository.deleteAll(photos);
            galleryRepository.deleteById(id);
        });

        return ResponseEntity.ok(Map.of("message", "Gallery topic deleted successfully."));
    }
}
