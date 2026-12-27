package com.moviemate.backend.service.impl;

import com.moviemate.backend.common.response.PageResponse;
import com.moviemate.backend.common.utils.PageableUtils;
import com.moviemate.backend.dto.request.DeleteMyAccountRequest;
import com.moviemate.backend.dto.request.UpdateUserProfileRequest;
import com.moviemate.backend.dto.response.UserAdminListResponse;
import com.moviemate.backend.dto.response.UserProfileResponse;
import com.moviemate.backend.dto.response.UserRoleResponse;
import com.moviemate.backend.entity.User;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.mapper.UserMapper;
import com.moviemate.backend.repository.UserRepository;
import com.moviemate.backend.repository.UserRoleRepository;
import com.moviemate.backend.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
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
                    HttpStatus.CONFLICT
            );
        }

        userMapper.updateProfile(user, request);

        User updatedUser = userRepository.save(user);

        return userMapper.toProfileResponse(updatedUser);
    }

    @Override
    public PageResponse<UserAdminListResponse> getAdminUsers(
            Integer page,
            Integer size,
            String keyword,
            String role,
            String status,
            LocalDate createdFrom,
            LocalDate createdTo
    ) {
        // Kiểm tra khoảng ngày hợp lệ
        if (createdFrom != null && createdTo != null && createdFrom.isAfter(createdTo)) {
            throw new AppException("USER_INVALID_DATE_RANGE", HttpStatus.BAD_REQUEST);
        }

        // Không truyền thì dùng mốc rất xa để không giới hạn
        LocalDateTime from = createdFrom == null
                ? LocalDateTime.of(1970, 1, 1, 0, 0)
                : createdFrom.atStartOfDay();

        // Cộng 1 ngày để lấy trọn ngày cuối: createdAt < 00:00 của ngày kế tiếp
        LocalDateTime toExclusive = createdTo == null
                ? LocalDateTime.of(9999, 12, 31, 0, 0)
                : createdTo.plusDays(1).atStartOfDay();

        // Không truyền null xuống PostgreSQL: rỗng/null đổi thành "" hoặc "%"
        String safeRole = (role == null || role.isBlank()) ? "" : role.trim().toLowerCase();
        String safeStatus = (status == null || status.isBlank()) ? "" : status.trim().toLowerCase();
        String pattern = (keyword == null || keyword.isBlank())
                ? "%"
                : "%" + keyword.trim().toLowerCase() + "%";

        Pageable pageable = PageableUtils.createPageable(page, size, "userId", "desc");

        Page<UserAdminListResponse> pageResult = userRepository.searchAdminUsers(
                safeRole,
                safeStatus,
                pattern,
                from,
                toExclusive,
                pageable
        );

        List<UserAdminListResponse> items = pageResult.getContent();
        if (!items.isEmpty()) {
            List<Integer> userIds = items.stream()
                    .map(UserAdminListResponse::getUserId)
                    .toList();

            Map<Integer, List<UserRoleResponse>> rolesByUserId = userRoleRepository
                    .findByUserIdsWithRoleAndCinema(userIds)
                    .stream()
                    .collect(Collectors.groupingBy(
                            ur -> ur.getUser().getUserId(),
                            Collectors.mapping(userMapper::toUserRoleResponse, Collectors.toList())
                    ));

            items.forEach(item ->
                    item.setRoles(rolesByUserId.getOrDefault(item.getUserId(), List.of()))
            );
        }

        return PageResponse.from(pageResult);
    }

    @Override
    @Transactional
    public void softDeleteUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        "USER_NOT_FOUND",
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
                    HttpStatus.BAD_REQUEST
            );
        }

        markUserAsDeleted(user);
    }

    private User findActiveUserByEmail(String email) {
        return userRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new AppException(
                        "USER_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));
    }

    private void validateUserCanBeDeleted(User user) {
        if (user.getDeletedAt() != null) {
            throw new AppException(
                    "USER_ALREADY_DELETED",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Không cho xóa tài khoản SUPER_ADMIN để tránh mất quyền quản trị hệ thống.
        boolean isSuperAdmin = userRoleRepository
                .existsByUser_UserIdAndRole_CodeIgnoreCase(user.getUserId(), "SUPER_ADMIN");

        if (isSuperAdmin) {
            throw new AppException(
                    "USER_CANNOT_DELETE_ADMIN",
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
