package com.moviemate.backend.validator;

import com.moviemate.backend.entity.User;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class AuthValidator {

    private final UserRepository userRepository;

    public AuthValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void validateAccountActive(User user) {
        if ("blocked".equalsIgnoreCase(user.getStatus())) {
            throw new AppException("AUTH_ACCOUNT_BLOCKED", HttpStatus.FORBIDDEN);
        }
        if ("inactive".equalsIgnoreCase(user.getStatus())) {
            throw new AppException("AUTH_ACCOUNT_INACTIVE", HttpStatus.FORBIDDEN);
        }
    }
    public void validateMobileUserRole(List<String> roleCodes) {
        boolean isCustomer = roleCodes.stream()
                .anyMatch(code -> "CUSTOMER".equalsIgnoreCase(code));
        if (!isCustomer) {
            throw new AppException("AUTH_ROLE_NOT_ALLOWED", HttpStatus.FORBIDDEN);
        }
    }

    public void validateAdminOrStaffRole(List<String> roleCodes) {
        // Có ít nhất 1 vai trò thuộc nhóm quản trị/nhân viên (khác CUSTOMER).
        boolean hasInternalRole = roleCodes.stream()
                .anyMatch(code -> !"CUSTOMER".equalsIgnoreCase(code));
        if (!hasInternalRole) {
            throw new AppException("AUTH_ADMIN_ROLE_NOT_ALLOWED", HttpStatus.FORBIDDEN);
        }
    }

    public void validateEmailNotExists(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailAndDeletedAtIsNull(normalizedEmail)) {
            throw new AppException(
                    "AUTH_EMAIL_EXISTS",
                    HttpStatus.CONFLICT
            );
        }
    }

    public void validatePhoneNotExists(String phone) {
        if (userRepository.existsByPhoneAndDeletedAtIsNull(phone.trim())) {
            throw new AppException(
                    "AUTH_PHONE_EXISTS",
                    HttpStatus.CONFLICT
            );
        }
    }
}
