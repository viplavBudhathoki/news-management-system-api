package com.sajhanews.api.advertisements;

import com.sajhanews.api.helpers.FileStorageHelper;
import com.sajhanews.api.helpers.JwtHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/advertisements")
public class AdvertisementController {

    private static final Set<String> ALLOWED_POSITIONS = Set.of("header", "sidebar", "footer", "article");

    private final AdvertisementRepository adRepository;
    private final JwtHelper jwtHelper;
    private final FileStorageHelper fileStorage;

    public AdvertisementController(
            AdvertisementRepository adRepository,
            JwtHelper jwtHelper,
            FileStorageHelper fileStorage) {
        this.adRepository = adRepository;
        this.jwtHelper = jwtHelper;
        this.fileStorage = fileStorage;
    }

    @GetMapping
    public List<Advertisement> list(HttpServletRequest request) {
        boolean isAdmin = jwtHelper.verifyRequestOptional(request) != null;
        if (isAdmin) {
            return adRepository.findAllByOrderByIdDesc();
        }
        return adRepository.findByStatusOrderByIdDesc(1);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> save(
            HttpServletRequest request,
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam(value = "title", defaultValue = "") String title,
            @RequestParam(value = "link_url", defaultValue = "") String linkUrl,
            @RequestParam(value = "position", defaultValue = "") String position,
            @RequestParam(value = "status", defaultValue = "1") Integer status,
            @RequestParam(value = "image_url", required = false) MultipartFile imageFile) {

        jwtHelper.requireAuth(request);

        if (title.isBlank() || position.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title and position are required.");
        }
        if (!ALLOWED_POSITIONS.contains(position.trim())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid position. Choose header, sidebar, footer, or article."
            );
        }

        Advertisement ad;
        if (id != null) {
            ad = adRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Advertisement not found."));
        } else {
            ad = new Advertisement();
        }

        if (imageFile != null && !imageFile.isEmpty()) {
            String newPath = fileStorage.saveMedia(imageFile, "ads", "ad");
            fileStorage.deleteFile(ad.getImageUrl());
            ad.setImageUrl(newPath);
        }

        if (ad.getImageUrl() == null || ad.getImageUrl().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An advertisement banner image or video is required.");
        }

        ad.setTitle(title.trim());
        ad.setLinkUrl(linkUrl.trim());
        ad.setPosition(position.trim());
        ad.setStatus(status);

        Advertisement saved = adRepository.save(ad);

        if (id != null) {
            return ResponseEntity.ok(Map.of("message", "Advertisement updated successfully."));
        }
        return ResponseEntity.ok(Map.of(
                "message", "Advertisement created successfully.",
                "id", saved.getId()
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            HttpServletRequest request,
            @PathVariable Integer id) {
        jwtHelper.requireAuth(request);

        adRepository.findById(id).ifPresent(ad -> {
            fileStorage.deleteFile(ad.getImageUrl());
            adRepository.deleteById(id);
        });

        return ResponseEntity.ok(Map.of("message", "Advertisement deleted successfully."));
    }
}
