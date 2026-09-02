package com.sajhanews.api.helpers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Component
public class FileStorageHelper {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final long MAX_VIDEO_SIZE = 50 * 1024 * 1024; // 50MB
    private static final Set<String> IMAGE_TYPES = Set.of(
        "image/jpeg", "image/png", "image/gif", "image/webp"
    );
    private static final Set<String> FAVICON_TYPES = Set.of(
        "image/jpeg", "image/png", "image/gif", "image/webp",
        "image/x-icon", "image/vnd.microsoft.icon"
    );
    private static final Set<String> VIDEO_TYPES = Set.of(
        "video/mp4", "video/webm", "video/ogg", "video/quicktime"
    );

    private final Path uploadRoot;

    public FileStorageHelper(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String saveImage(MultipartFile file, String subFolder, String prefix, boolean allowIco) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType();
        Set<String> allowed = allowIco ? FAVICON_TYPES : IMAGE_TYPES;
        if (contentType == null || !allowed.contains(contentType.toLowerCase())) {
            String message = allowIco
                ? "Only image/favicon files are allowed."
                : "Only JPG, PNG, GIF, and WEBP images are allowed.";
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }

        if (!allowIco && file.getSize() > MAX_IMAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image size must be less than 5MB.");
        }

        return storeFile(file, subFolder, prefix);
    }

    public String saveMedia(MultipartFile file, String subFolder, String prefix) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        if (IMAGE_TYPES.contains(contentType)) {
            if (file.getSize() > MAX_IMAGE_SIZE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image size must be less than 5MB.");
            }
            return storeFile(file, subFolder, prefix);
        }

        if (VIDEO_TYPES.contains(contentType)) {
            if (file.getSize() > MAX_VIDEO_SIZE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Video size must be less than 50MB.");
            }
            return storeFile(file, subFolder, prefix);
        }

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Only JPG, PNG, GIF, WEBP images or MP4, WEBM, OGG, MOV videos are allowed."
        );
    }

    private String storeFile(MultipartFile file, String subFolder, String prefix) {
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
        }

        String fileName = prefix + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12) + ext;
        Path targetDir = (subFolder != null && !subFolder.isBlank())
            ? uploadRoot.resolve(subFolder).normalize()
            : uploadRoot;

        try {
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(fileName).normalize();
            file.transferTo(targetFile.toFile());
            return (subFolder != null && !subFolder.isBlank())
                ? "uploads/" + subFolder + "/" + fileName
                : "uploads/" + fileName;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save uploaded file.");
        }
    }

    public void deleteFile(String relativePath) {
        if (relativePath == null || relativePath.isBlank() || relativePath.startsWith("http")) {
            return;
        }
        String cleaned = relativePath.replace("\\", "/").replaceFirst("^/+", "");
        if (cleaned.startsWith("uploads/")) {
            cleaned = cleaned.substring("uploads/".length());
        }
        try {
            Path target = uploadRoot.resolve(cleaned).normalize();
            if (target.startsWith(uploadRoot)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
            // Ignore cleanup failure for missing/locked files
        }
    }
}
