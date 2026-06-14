package com.moviemate.backend.service.impl;

import com.moviemate.backend.dto.request.DeleteMyAccountRequest;
import com.moviemate.backend.dto.request.UpdateUserProfileRequest;
import com.moviemate.backend.dto.response.UserProfileResponse;
import com.moviemate.backend.entity.User;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.mapper.UserMapper;
import com.moviemate.backend.repository.UserRepository;
import com.moviemate.backend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserProfileResponse getMyProfile(String email) {
        User user = findActiveUserByEmail(email);
        return userMapper.toProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateMyProfile(String email, UpdateUserProfileRequest request) {
        User user = findActiveUserByEmail(email);

        String normalizedPhone = request.getPhone().trim();

        boolean phoneExists =
                userRepository.existsByPhoneAndUserIdNotAndDeletedAtIsNull(
                        normalizedPhone,
                        user.getUserId()
                );

        if (phoneExists) {
            throw new AppException(
                    "USER_PHONE_EXISTS",
                    "Số điện thoại đã được tài khoản khác sử dụng",
                    HttpStatus.CONFLICT
            );
        }

        userMapper.updateProfile(user, request);

        User updatedUser = userRepository.save(user);

        return userMapper.toProfileResponse(updatedUser);
    }

    @Override
    @Transactional
    public void softDeleteUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        "USER_NOT_FOUND",
                        "Không tìm thấy người dùng",
                        HttpStatus.NOT_FOUND
                ));

        validateUserCanBeDeleted(user);
        markUserAsDeleted(user);
    }

    @Override
    @Transactional
    public void softDeleteMyAccount(
            String email,
            DeleteMyAccountRequest request
    ) {
        User user = findActiveUserByEmail(email);

        validateUserCanBeDeleted(user);

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        )) {
            throw new AppException(
                    "USER_INVALID_PASSWORD",
                    "Mật khẩu không đúng",
                    HttpStatus.BAD_REQUEST
            );
        }

        markUserAsDeleted(user);
    }

    private User findActiveUserByEmail(String email) {
        return userRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new AppException(
                        "USER_NOT_FOUND",
                        "Không tìm thấy người dùng",
                        HttpStatus.NOT_FOUND
                ));
    }

    private void validateUserCanBeDeleted(User user) {
        if (user.getDeletedAt() != null) {
            throw new AppException(
                    "USER_ALREADY_DELETED",
                    "Người dùng đã bị xóa trước đó",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Không cho xóa tài khoản admin để tránh mất quyền quản trị hệ thống.
        if ("admin".equalsIgnoreCase(user.getRole())) {
            throw new AppException(
                    "USER_CANNOT_DELETE_ADMIN",
                    "Không được xóa tài khoản admin",
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    private void markUserAsDeleted(User user) {
        LocalDateTime now = LocalDateTime.now();

        // Email có unique constraint nên phải đổi email để email cũ có thể đăng ký lại.
        user.setEmail(
                "deleted_"
                        + user.getUserId()
                        + "_"
                        + System.currentTimeMillis()
                        + "@deleted.local"
        );

        // Tài khoản bị vô hiệu hóa, còn deletedAt là dấu hiệu chính để xác định đã xóa mềm.
        user.setStatus("inactive");
        user.setDeletedAt(now);
        user.setUpdatedAt(now);

        userRepository.save(user);
    }
}
