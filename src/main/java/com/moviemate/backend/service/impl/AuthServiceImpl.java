package com.moviemate.backend.service.impl;

import com.moviemate.backend.common.i18n.MessageHelper;
import com.moviemate.backend.dto.request.*;
import com.moviemate.backend.dto.response.LoginResponse;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.UserResponse;
import com.moviemate.backend.entity.PasswordResetToken;
import com.moviemate.backend.entity.Role;
import com.moviemate.backend.entity.User;
import com.moviemate.backend.entity.UserRole;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.mapper.AuthMapper;
import com.moviemate.backend.repository.PasswordResetTokenRepository;
import com.moviemate.backend.repository.RoleRepository;
import com.moviemate.backend.repository.UserRepository;
import com.moviemate.backend.repository.UserRoleRepository;
import com.moviemate.backend.security.JwtService;
import com.moviemate.backend.service.AuthService;
import com.moviemate.backend.validator.AuthValidator;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${app.password-reset.log-otp:true}")
    private boolean logResetOtp;

    @Value("${app.otp.expiration-minutes:5}")
    private long otpExpirationMinutes;

    private final UserRepository userRepository;
    private final AuthValidator authValidator;
    private final AuthMapper authMapper;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final MessageHelper messageHelper;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    public AuthServiceImpl(
            UserRepository userRepository,
            AuthValidator authValidator,
            AuthMapper authMapper,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            PasswordResetTokenRepository passwordResetTokenRepository,
            MessageHelper messageHelper, UserRoleRepository userRoleRepository, RoleRepository roleRepository
    ) {
        this.userRepository = userRepository;
        this.authValidator = authValidator;
        this.authMapper = authMapper;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.messageHelper = messageHelper;
        this.userRoleRepository = userRoleRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public LoginResponse loginForMobile(LoginRequest request) {
        User user = authenticate(request);
        authValidator.validateAccountActive(user);
        List<UserRole> userRoles = userRoleRepository.findByUserIdWithRoleAndCinema(user.getUserId());
        List<String> roleCodes = extractRoleCodes(userRoles);
        authValidator.validateMobileUserRole(roleCodes);
        List<String> permissions = userRoleRepository.findPermissionCodesByUserId(user.getUserId());
        String accessToken = jwtService.generateToken(user, roleCodes);
        return authMapper.toLoginResponse(user, accessToken, userRoles, permissions);
    }

    @Override
    public LoginResponse loginForAdmin(LoginRequest request) {
        User user = authenticate(request);
        authValidator.validateAccountActive(user);
        List<UserRole> userRoles = userRoleRepository.findByUserIdWithRoleAndCinema(user.getUserId());
        List<String> roleCodes = extractRoleCodes(userRoles);
        authValidator.validateAdminOrStaffRole(roleCodes);
        List<String> permissions = userRoleRepository.findPermissionCodesByUserId(user.getUserId());
        String accessToken = jwtService.generateToken(user, roleCodes);
        return authMapper.toLoginResponse(user, accessToken, userRoles, permissions);
    }

    @Override
    public UserResponse getCurrentAdmin(String email) {
        User user = userRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new AppException("USER_NOT_FOUND", HttpStatus.NOT_FOUND));
        authValidator.validateAccountActive(user);
        List<UserRole> userRoles = userRoleRepository.findByUserIdWithRoleAndCinema(user.getUserId());
        List<String> roleCodes = extractRoleCodes(userRoles);
        authValidator.validateAdminOrStaffRole(roleCodes);
        List<String> permissions = userRoleRepository.findPermissionCodesByUserId(user.getUserId());
        return authMapper.toUserResponse(user, userRoles, permissions);
    }

    @Override
    @Transactional // Bắt buộc có @Transactional để lưu User + UserRole cùng 1 giao dịch
    public UserResponse registerForMobile(RegisterRequest request) {
        authValidator.validateEmailNotExists(request.getEmail());
        authValidator.validatePhoneNotExists(request.getPhone());
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User savedUser = userRepository.save(authMapper.toUserEntity(request, encodedPassword));
        Role customerRole = roleRepository.findByCodeIgnoreCase("CUSTOMER")
                .orElseThrow(() -> new AppException("ROLE_NOT_FOUND", HttpStatus.NOT_FOUND));
        UserRole userRole = new UserRole();
        userRole.setUser(savedUser);
        userRole.setRole(customerRole);
        userRole.setCreatedAt(LocalDateTime.now());
        UserRole savedUserRole = userRoleRepository.save(userRole);
        return authMapper.toUserResponse(savedUser, List.of(savedUserRole), List.of());
    }

    @Override
    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailAndDeletedAtIsNull(email).orElse(null);

        if (user == null || !"active".equalsIgnoreCase(user.getStatus())) {
            // Luôn trả cùng một message để người ngoài không dò được email nào đã đăng ký hay bị khóa.
            return new MessageResponse(messageHelper.get("success.auth.forgot_password"));
        }

        // Vô hiệu hóa toàn bộ OTP cũ chưa sử dụng trước khi tạo mã mới.
        passwordResetTokenRepository.invalidateActiveTokensByUser(user);

        String otp = generateOtp();

        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setOtpCode(otp);
        token.setExpiredAt(LocalDateTime.now().plusMinutes(otpExpirationMinutes));
        token.setUsed(false);
        token.setCreatedAt(LocalDateTime.now());

        passwordResetTokenRepository.save(token);

        // Tạm thời in OTP ra console để test bằng Postman cho đến khi có chức năng gửi mail.
        // Khi chạy production phải đặt PASSWORD_RESET_LOG_OTP=false vì OTP là dữ liệu nhạy cảm.
        if (logResetOtp) {
            log.info("Password reset OTP for {}: {}", user.getEmail(), otp);
        }

        return new MessageResponse(messageHelper.get("success.auth.forgot_password"));
    }

    @Override
    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new AppException(
                        "AUTH_EMAIL_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));

        authValidator.validateAccountActive(user);

        PasswordResetToken token = passwordResetTokenRepository
                .findTopByUserAndOtpCodeAndUsedFalseOrderByCreatedAtDesc(
                        user,
                        request.getOtpCode().trim()
                )
                .orElseThrow(() -> new AppException(
                        "AUTH_INVALID_OTP",
                        HttpStatus.BAD_REQUEST
                ));

        if (token.getExpiredAt().isBefore(LocalDateTime.now())) {
            throw new AppException(
                    "AUTH_OTP_EXPIRED",
                    HttpStatus.BAD_REQUEST
            );
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());

        token.setUsed(true);

        userRepository.save(user);
        passwordResetTokenRepository.save(token);

        return new MessageResponse(messageHelper.get("success.auth.reset_password"));
    }



    private User authenticate(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailAndDeletedAtIsNull(normalizedEmail)
                .orElseThrow(() -> new AppException(
                        "AUTH_INVALID_CREDENTIALS",
                        HttpStatus.UNAUTHORIZED
                ));

        if (isLegacyPlainPassword(user, request.getPassword())) {
            upgradePasswordToBCrypt(user, request.getPassword());
            return user;
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AppException(
                    "AUTH_INVALID_CREDENTIALS",
                    HttpStatus.UNAUTHORIZED
            );
        }

        return user;
    }
    private boolean isLegacyPlainPassword(User user, String rawPassword) {
        String currentPassword = user.getPasswordHash();

        boolean isBCryptPassword = currentPassword != null
                && currentPassword.startsWith("$2");

        return !isBCryptPassword && currentPassword.equals(rawPassword);
    }

    private void upgradePasswordToBCrypt(User user, String rawPassword) {
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }
    private String generateOtp() {
        int otp = SECURE_RANDOM.nextInt(900000) + 100000;
        return String.valueOf(otp);
    }

    private List<String> extractRoleCodes(List<UserRole> userRoles) {
        return userRoles.stream()
                .map(ur -> ur.getRole().getCode())
                .distinct()
                .toList();
    }

}
