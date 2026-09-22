package com.sajhanews.api.categories;

import com.sajhanews.api.helpers.JwtHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final JwtHelper jwtHelper;

    public CategoryController(CategoryRepository categoryRepository, JwtHelper jwtHelper) {
        this.categoryRepository = categoryRepository;
        this.jwtHelper = jwtHelper;
    }

    @GetMapping
    public List<Category> getAll() {
        return categoryRepository.findAllByOrderByNameEnAsc();
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> save(
            HttpServletRequest request,
            @RequestBody Map<String, Object> body) {
        jwtHelper.requireAuth(request);

        Integer id = body.get("id") instanceof Number num ? num.intValue() : null;
        String nameEn = body.get("name_en") != null ? body.get("name_en").toString().trim() : "";
        String nameNe = body.get("name_ne") != null ? body.get("name_ne").toString().trim() : "";
        String rawSlug = body.get("slug") != null ? body.get("slug").toString().trim() : "";

        if (nameEn.isEmpty() || nameNe.isEmpty() || rawSlug.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "English name, Nepali name, and slug are required.");
        }

        String slug = rawSlug.toLowerCase()
                .replaceAll("[^a-z0-9-]+", "-")
                .replaceAll("^-+|-+$", "");

        if (id != null) {
            if (categoryRepository.existsBySlugAndIdNot(slug, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A category with this slug already exists.");
            }
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found."));
            category.setNameEn(nameEn);
            category.setNameNe(nameNe);
            category.setSlug(slug);
            categoryRepository.save(category);
            return ResponseEntity.ok(Map.of("message", "Category updated successfully."));
        } else {
            if (categoryRepository.existsBySlug(slug)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A category with this slug already exists.");
            }
            Category category = new Category();
            category.setNameEn(nameEn);
            category.setNameNe(nameNe);
            category.setSlug(slug);
            Category saved = categoryRepository.save(category);
            return ResponseEntity.ok(Map.of(
                    "message", "Category created successfully.",
                    "id", saved.getId()
            ));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            HttpServletRequest request,
            @PathVariable Integer id) {
        jwtHelper.requireAuth(request);
        categoryRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Category deleted successfully."));
    }
}
