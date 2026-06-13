package com.moviemate.backend.repository;

import com.moviemate.backend.entity.PasswordResetToken;
import com.moviemate.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Integer> {

    Optional<PasswordResetToken> findTopByUserAndOtpCodeAndUsedFalseOrderByCreatedAtDesc(
            User user,
            String otpCode
    );
}