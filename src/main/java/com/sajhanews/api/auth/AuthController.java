package com.sajhanews.api.auth;

import com.sajhanews.api.helpers.EmailHelper;
import com.sajhanews.api.helpers.FileStorageHelper;
import com.sajhanews.api.helpers.JwtHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordResetRepository passwordResetRepository;
    private final JwtHelper jwtHelper;
    private final EmailHelper emailHelper;
    private final FileStorageHelper fileStorage;

    public AuthController(
            UserRepository userRepository,
            PasswordResetRepository passwordResetRepository,
            JwtHelper jwtHelper,
            EmailHelper emailHelper,
            FileStorageHelper fileStorage) {
        this.userRepository = userRepository;
        this.passwordResetRepository = passwordResetRepository;
        this.jwtHelper = jwtHelper;
        this.emailHelper = emailHelper;
        this.fileStorage = fileStorage;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = trim(body.get("username"));
        String password = trim(body.get("password"));

        if (username.isEmpty() || password.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username and password are required.");
        }

        User admin = userRepository.findByUsernameOrEmail(username, username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username/email or password."));

        if (!JwtHelper.verifyPassword(password, admin.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username/email or password.");
        }

        String token = jwtHelper.generateToken(admin);
        return ResponseEntity.ok(Map.of(
                "message", "Login successful.",
                "token", token,
                "user", toUserInfo(admin)
        ));
    }

    @RequestMapping(value = "/verify", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Map<String, Object>> verify(HttpServletRequest request) {
        Map<String, Object> payload = jwtHelper.requireAuth(request);
        Integer adminId = ((Number) payload.get("id")).intValue();

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found."));

        return ResponseEntity.ok(Map.of(
                "valid", true,
                "user", toUserInfo(admin)
        ));
    }

    @PostMapping(value = "/profile", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> updateProfile(
            HttpServletRequest request,
            @RequestBody Map<String, String> body) {
        Map<String, Object> payload = jwtHelper.requireAuth(request);
        Integer adminId = ((Number) payload.get("id")).intValue();

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        // Mode 1: Change password from AdminSettings (current_password + new_password)
        if (body.containsKey("current_password") || body.containsKey("new_password")) {
            String currentPassword = trim(body.get("current_password"));
            String newPassword = trim(body.get("new_password"));

            if (currentPassword.isEmpty() || newPassword.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password and new password are required.");
            }
            if (!JwtHelper.verifyPassword(currentPassword, admin.getPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
            }
            if (newPassword.length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters long.");
            }

            admin.setPassword(JwtHelper.hashPassword(newPassword));
            userRepository.save(admin);

            String newToken = jwtHelper.generateToken(admin);
            return ResponseEntity.ok(Map.of(
                    "message", "Password changed successfully.",
                    "token", newToken,
                    "user", toUserInfo(admin)
            ));
        }

        // Mode 2: Update name / username / email / optional password (JSON)
        return saveProfileFields(
                admin,
                trim(body.get("name")),
                trim(body.get("username")),
                trim(body.get("email")),
                trim(body.get("password")),
                false,
                null
        );
    }

    @PostMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> updateProfileMultipart(
            HttpServletRequest request,
            @RequestParam(value = "name", defaultValue = "") String name,
            @RequestParam(value = "username", defaultValue = "") String username,
            @RequestParam(value = "email", defaultValue = "") String email,
            @RequestParam(value = "password", defaultValue = "") String password,
            @RequestParam(value = "delete_avatar", defaultValue = "false") String deleteAvatar,
            @RequestParam(value = "avatar", required = false) MultipartFile avatarFile) {
        Map<String, Object> payload = jwtHelper.requireAuth(request);
        Integer adminId = ((Number) payload.get("id")).intValue();

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        return saveProfileFields(
                admin,
                trim(name),
                trim(username),
                trim(email),
                trim(password),
                "true".equalsIgnoreCase(deleteAvatar),
                avatarFile
        );
    }

    private ResponseEntity<Map<String, Object>> saveProfileFields(
            User admin,
            String name,
            String username,
            String email,
            String password,
            boolean deleteAvatar,
            MultipartFile avatarFile) {
        if (username.isEmpty() || email.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username and email are required.");
        }

        if (!password.isEmpty()) {
            if (password.length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters long.");
            }
            admin.setPassword(JwtHelper.hashPassword(password));
        }

        if (deleteAvatar) {
            fileStorage.deleteFile(admin.getAvatar());
            admin.setAvatar(null);
        } else if (avatarFile != null && !avatarFile.isEmpty()) {
            String newAvatar = fileStorage.saveImage(avatarFile, "avatars", "avatar", false);
            fileStorage.deleteFile(admin.getAvatar());
            admin.setAvatar(newAvatar);
        }

        if (!name.isEmpty()) {
            admin.setName(name);
        }
        admin.setUsername(username);
        admin.setEmail(email);
        userRepository.save(admin);

        String newToken = jwtHelper.generateToken(admin);
        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully.",
                "token", newToken,
                "user", toUserInfo(admin)
        ));
    }

    @PostMapping("/forgot-password")
    @Transactional
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody Map<String, String> body) {
        String identity = trim(body.get("username"));
        if (identity.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username or email is required.");
        }

        var userOpt = userRepository.findByUsernameOrEmail(identity, identity);
        if (userOpt.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "message", "If the account exists, a 6-digit OTP has been sent to your email."
            ));
        }

        User user = userOpt.get();
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No email address is configured for this account.");
        }

        // Invalidate any previous unused OTPs for this admin
        LocalDateTime now = LocalDateTime.now();
        var oldResets = passwordResetRepository.findByAdminIdAndUsedAtIsNull(user.getId());
        for (PasswordReset old : oldResets) {
            old.setUsedAt(now);
        }
        if (!oldResets.isEmpty()) {
            passwordResetRepository.saveAll(oldResets);
        }

        String otpCode = generateSixDigitOtp();
        String otpHash = sha256Hex(otpCode);

        PasswordReset reset = new PasswordReset();
        reset.setAdminId(user.getId());
        reset.setTokenHash(otpHash);
        reset.setExpiresAt(now.plusMinutes(10));
        passwordResetRepository.save(reset);

        emailHelper.sendPasswordResetOtp(user.getEmail(), user.getUsername(), otpCode);

        return ResponseEntity.ok(Map.of(
                "message", "If the account exists, a 6-digit OTP has been sent to your email."
        ));
    }

    @PostMapping("/reset-password")
    @Transactional
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, String> body) {
        String otp = trim(body.containsKey("otp") ? body.get("otp") : body.get("token"));
        String password = trim(body.get("password"));

        if (otp.isEmpty() || password.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP code and new password are required.");
        }
        if (password.length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters long.");
        }

        String otpHash = sha256Hex(otp);
        PasswordReset record = passwordResetRepository
                .findFirstByTokenHashAndUsedAtIsNullAndExpiresAtAfter(otpHash, LocalDateTime.now())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid, used, or expired OTP code."));

        User admin = userRepository.findById(record.getAdminId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account no longer exists."));

        record.setUsedAt(LocalDateTime.now());
        passwordResetRepository.save(record);

        admin.setPassword(JwtHelper.hashPassword(password));
        userRepository.save(admin);

        return ResponseEntity.ok(Map.of(
                "message", "Password has been reset successfully. You can now login with your new credentials."
        ));
    }

    private Map<String, Object> toUserInfo(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("name", user.getName());
        map.put("email", user.getEmail());
        map.put("avatar", user.getAvatar());
        return map;
    }

    private String trim(String val) {
        return val == null ? "" : val.trim();
    }

    private String generateSixDigitOtp() {
        int code = new SecureRandom().nextInt(1_000_000);
        return String.format("%06d", code);
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
