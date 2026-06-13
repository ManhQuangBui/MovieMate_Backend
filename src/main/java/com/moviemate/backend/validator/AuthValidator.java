package com.moviemate.backend.validator;

import com.moviemate.backend.entity.User;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class AuthValidator {

    private final UserRepository userRepository;

    public AuthValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void validateMobileUserRole(User user) {
        if (!"user".equalsIgnoreCase(user.getRole())) {
            throw new AppException(
                    "AUTH_ROLE_NOT_ALLOWED",
                    "This account cannot sign in to the mobile application",
                    HttpStatus.FORBIDDEN
            );
        }
    }

    public void validateAdminOrStaffRole(User user) {
        boolean isAdminOrStaff = "admin".equalsIgnoreCase(user.getRole())
                || "staff".equalsIgnoreCase(user.getRole());

        if (!isAdminOrStaff) {
            throw new AppException(
                    "AUTH_ADMIN_ROLE_NOT_ALLOWED",
                    "This account cannot sign in to the administration application",
                    HttpStatus.FORBIDDEN
            );
        }
    }

    public void validateEmailNotExists(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailAndDeletedAtIsNull(normalizedEmail)) {
            throw new AppException(
                    "AUTH_EMAIL_EXISTS",
                    "Email already exists",
                    HttpStatus.CONFLICT
            );
        }
    }

    public void validatePhoneNotExists(String phone) {
        if (userRepository.existsByPhoneAndDeletedAtIsNull(phone.trim())) {
            throw new AppException(
                    "AUTH_PHONE_EXISTS",
                    "Phone number already exists",
                    HttpStatus.CONFLICT
            );
        }
    }
}
