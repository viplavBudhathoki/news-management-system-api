package com.sajhanews.api.news;

import com.sajhanews.api.helpers.FileStorageHelper;
import com.sajhanews.api.helpers.JwtHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsRepository newsRepository;
    private final JwtHelper jwtHelper;
    private final FileStorageHelper fileStorage;

    public NewsController(NewsRepository newsRepository, JwtHelper jwtHelper, FileStorageHelper fileStorage) {
        this.newsRepository = newsRepository;
        this.jwtHelper = jwtHelper;
        this.fileStorage = fileStorage;
    }

    @GetMapping
    public List<News> list(
            HttpServletRequest request,
            @RequestParam(value = "category", required = false) String categorySlug,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "is_featured", required = false) Integer isFeatured,
            @RequestParam(value = "is_breaking", required = false) Integer isBreaking,
            @RequestParam(value = "limit", required = false) Integer limit) {

        boolean isAdmin = jwtHelper.verifyRequestOptional(request) != null;
        String cleanCategory = (categorySlug == null || categorySlug.isBlank()) ? null : categorySlug.trim();
        String cleanSearch = (search == null || search.isBlank()) ? null : search.trim();
        Pageable pageable = (limit != null && limit > 0) ? PageRequest.of(0, limit) : Pageable.unpaged();

        return newsRepository.findFiltered(!isAdmin, cleanCategory, isFeatured, isBreaking, cleanSearch, pageable);
    }

    @GetMapping("/{id}")
    public News getOne(HttpServletRequest request, @PathVariable Integer id) {
        boolean isAdmin = jwtHelper.verifyRequestOptional(request) != null;
        News article = newsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found."));

        if (!isAdmin && (article.getPublished() == null || article.getPublished() != 1)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found.");
        }
        return article;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> save(
            HttpServletRequest request,
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam(value = "category_id", required = false) Integer categoryId,
            @RequestParam(value = "title_en", defaultValue = "") String titleEn,
            @RequestParam(value = "title_ne", defaultValue = "") String titleNe,
            @RequestParam(value = "summary_en", defaultValue = "") String summaryEn,
            @RequestParam(value = "summary_ne", defaultValue = "") String summaryNe,
            @RequestParam(value = "content_en", defaultValue = "") String contentEn,
            @RequestParam(value = "content_ne", defaultValue = "") String contentNe,
            @RequestParam(value = "is_featured", defaultValue = "0") Integer isFeatured,
            @RequestParam(value = "is_breaking", defaultValue = "0") Integer isBreaking,
            @RequestParam(value = "published", defaultValue = "1") Integer published,
            @RequestParam(value = "featured_image", required = false) MultipartFile featuredImageFile) {

        jwtHelper.requireAuth(request);

        if (categoryId == null || titleEn.isBlank() || titleNe.isBlank()
                || contentEn.isBlank() || contentNe.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category, English/Nepali titles, and English/Nepali content are required."
            );
        }

        News article;
        if (id != null) {
            article = newsRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found."));
        } else {
            article = new News();
        }

        if (featuredImageFile != null && !featuredImageFile.isEmpty()) {
            String newPath = fileStorage.saveImage(featuredImageFile, "news", "news", false);
            fileStorage.deleteFile(article.getFeaturedImage());
            article.setFeaturedImage(newPath);
        }

        article.setCategoryId(categoryId);
        article.setTitleEn(titleEn.trim());
        article.setTitleNe(titleNe.trim());
        article.setSummaryEn(summaryEn.trim());
        article.setSummaryNe(summaryNe.trim());
        article.setContentEn(contentEn.trim());
        article.setContentNe(contentNe.trim());
        article.setIsFeatured(isFeatured);
        article.setIsBreaking(isBreaking);
        article.setPublished(published);

        News saved = newsRepository.save(article);

        if (id != null) {
            return ResponseEntity.ok(Map.of("message", "News updated successfully."));
        }
        return ResponseEntity.ok(Map.of(
                "message", "News created successfully.",
                "id", saved.getId()
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            HttpServletRequest request,
            @PathVariable Integer id) {
        jwtHelper.requireAuth(request);

        newsRepository.findById(id).ifPresent(article -> {
            fileStorage.deleteFile(article.getFeaturedImage());
            newsRepository.deleteById(id);
        });

        return ResponseEntity.ok(Map.of("message", "News deleted successfully."));
    }
}
