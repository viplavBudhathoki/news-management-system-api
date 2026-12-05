package com.sajhanews.api.settings;

import com.sajhanews.api.helpers.FileStorageHelper;
import com.sajhanews.api.helpers.JwtHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final SiteSettingsRepository settingsRepository;
    private final JwtHelper jwtHelper;
    private final FileStorageHelper fileStorage;

    public SettingsController(
            SiteSettingsRepository settingsRepository,
            JwtHelper jwtHelper,
            FileStorageHelper fileStorage) {
        this.settingsRepository = settingsRepository;
        this.jwtHelper = jwtHelper;
        this.fileStorage = fileStorage;
    }

    @GetMapping
    public SiteSettings getSettings() {
        return settingsRepository.findById(1).orElseGet(() -> {
            SiteSettings defaults = new SiteSettings();
            defaults.setId(1);
            defaults.setSiteNameEn("Sajha News");
            defaults.setSiteNameNe("साझा समाचार");
            return defaults;
        });
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> saveSettings(
            HttpServletRequest request,
            @RequestParam(value = "site_name_en", defaultValue = "") String siteNameEn,
            @RequestParam(value = "site_name_ne", defaultValue = "") String siteNameNe,
            @RequestParam(value = "about_us_en", defaultValue = "") String aboutUsEn,
            @RequestParam(value = "about_us_ne", defaultValue = "") String aboutUsNe,
            @RequestParam(value = "privacy_policy_en", defaultValue = "") String privacyPolicyEn,
            @RequestParam(value = "privacy_policy_ne", defaultValue = "") String privacyPolicyNe,
            @RequestParam(value = "contact_email", defaultValue = "") String contactEmail,
            @RequestParam(value = "contact_phone", defaultValue = "") String contactPhone,
            @RequestParam(value = "address_en", defaultValue = "") String addressEn,
            @RequestParam(value = "address_ne", defaultValue = "") String addressNe,
            @RequestParam(value = "facebook", defaultValue = "") String facebook,
            @RequestParam(value = "instagram", defaultValue = "") String instagram,
            @RequestParam(value = "copyright", defaultValue = "") String copyright,
            @RequestParam(value = "delete_logo", defaultValue = "false") String deleteLogo,
            @RequestParam(value = "delete_favicon", defaultValue = "false") String deleteFavicon,
            @RequestParam(value = "logo_size", required = false) Integer logoSize,
            @RequestParam(value = "logo", required = false) MultipartFile logoFile,
            @RequestParam(value = "favicon", required = false) MultipartFile faviconFile) {

        jwtHelper.requireAuth(request);

        if (siteNameEn.isBlank() || siteNameNe.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Site name in both English and Nepali is required.");
        }

        SiteSettings settings = settingsRepository.findById(1).orElseGet(() -> {
            SiteSettings s = new SiteSettings();
            s.setId(1);
            return s;
        });

        if ("true".equalsIgnoreCase(deleteLogo)) {
            fileStorage.deleteFile(settings.getLogo());
            settings.setLogo(null);
        } else if (logoFile != null && !logoFile.isEmpty()) {
            String newLogo = fileStorage.saveImage(logoFile, "settings", "logo", false);
            fileStorage.deleteFile(settings.getLogo());
            settings.setLogo(newLogo);
        }

        if ("true".equalsIgnoreCase(deleteFavicon)) {
            fileStorage.deleteFile(settings.getFavicon());
            settings.setFavicon(null);
        } else if (faviconFile != null && !faviconFile.isEmpty()) {
            String newFavicon = fileStorage.saveImage(faviconFile, "settings", "favicon", true);
            fileStorage.deleteFile(settings.getFavicon());
            settings.setFavicon(newFavicon);
        }

        if (logoSize != null) {
            int clamped = Math.max(48, Math.min(logoSize, 200));
            settings.setLogoSize(clamped);
        } else if (settings.getLogoSize() == null) {
            settings.setLogoSize(110);
        }

        settings.setSiteNameEn(siteNameEn.trim());
        settings.setSiteNameNe(siteNameNe.trim());
        settings.setAboutUsEn(aboutUsEn.trim());
        settings.setAboutUsNe(aboutUsNe.trim());
        settings.setPrivacyPolicyEn(privacyPolicyEn.trim());
        settings.setPrivacyPolicyNe(privacyPolicyNe.trim());
        settings.setContactEmail(contactEmail.trim());
        settings.setContactPhone(contactPhone.trim());
        settings.setAddressEn(addressEn.trim());
        settings.setAddressNe(addressNe.trim());
        settings.setFacebook(facebook.trim());
        settings.setInstagram(instagram.trim());
        settings.setCopyright(copyright.trim());

        settingsRepository.save(settings);

        return ResponseEntity.ok(Map.of("message", "Settings updated successfully."));
    }
}
