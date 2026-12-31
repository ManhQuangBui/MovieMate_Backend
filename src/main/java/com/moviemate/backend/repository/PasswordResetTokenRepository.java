package com.moviemate.backend.repository;

import com.moviemate.backend.entity.PasswordResetToken;
import com.moviemate.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Integer> {

    Optional<PasswordResetToken> findTopByUserAndOtpCodeAndUsedFalseOrderByCreatedAtDesc(
            User user,
            String otpCode
    );

    // Vô hiệu hóa toàn bộ OTP cũ chưa dùng trước khi cấp OTP mới để tránh dùng lại mã cũ.
    @Modifying
    @Query("UPDATE PasswordResetToken t SET t.used = true WHERE t.user = :user AND t.used = false")
    void invalidateActiveTokensByUser(@Param("user") User user);
}
