package com.sajhanews.api.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PasswordResetRepository extends JpaRepository<PasswordReset, Integer> {
    Optional<PasswordReset> findFirstByTokenHashAndUsedAtIsNullAndExpiresAtAfter(
        String tokenHash,
        LocalDateTime now
    );

    List<PasswordReset> findByAdminIdAndUsedAtIsNull(Integer adminId);
}
