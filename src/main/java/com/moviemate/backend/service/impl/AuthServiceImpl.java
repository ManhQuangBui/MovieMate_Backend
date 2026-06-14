package com.moviemate.backend.service.impl;

import com.moviemate.backend.dto.request.*;
import com.moviemate.backend.dto.response.LoginResponse;
import com.moviemate.backend.dto.response.MessageResponse;
import com.moviemate.backend.dto.response.UserResponse;
import com.moviemate.backend.entity.PasswordResetToken;
import com.moviemate.backend.entity.User;
import com.moviemate.backend.exception.AppException;
import com.moviemate.backend.mapper.AuthMapper;
import com.moviemate.backend.repository.PasswordResetTokenRepository;
import com.moviemate.backend.repository.UserRepository;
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
import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${app.password-reset.log-otp:true}")
    private boolean logResetOtp;

    private final UserRepository userRepository;
    private final AuthValidator authValidator;
    private final AuthMapper authMapper;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    public AuthServiceImpl(
            UserRepository userRepository,
            AuthValidator authValidator,
            AuthMapper authMapper,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            PasswordResetTokenRepository passwordResetTokenRepository
    ) {
        this.userRepository = userRepository;
        this.authValidator = authValidator;
        this.authMapper = authMapper;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
    }

    @Override
    public LoginResponse loginForMobile(LoginRequest request) {
        User user = authenticate(request);

        authValidator.validateMobileUserRole(user);
        String accessToken = jwtService.generateToken(user);

        return authMapper.toLoginResponse(user, accessToken);
    }

    @Override
    public LoginResponse loginForAdmin(LoginRequest request) {
        User user = authenticate(request);

        authValidator.validateAdminOrStaffRole(user);
        String accessToken = jwtService.generateToken(user);

        return authMapper.toLoginResponse(user, accessToken);
    }

    @Override
    public UserResponse registerForMobile(RegisterRequest request) {
        authValidator.validateEmailNotExists(request.getEmail());
        authValidator.validatePhoneNotExists(request.getPhone());
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = authMapper.toUserEntity(request,encodedPassword);

        User savedUser = userRepository.save(user);
        return authMapper.toUserResponse(savedUser);
    }

    @Override
    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailAndDeletedAtIsNull(email).orElse(null);

        if (user == null) {
            // Luôn trả cùng một message để người ngoài không dò được email nào đã đăng ký.
            return new MessageResponse("A reset code will be sent if the email exists");
        }

        String otp = generateOtp();

        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setOtpCode(otp);
        token.setExpiredAt(LocalDateTime.now().plusMinutes(5));
        token.setUsed(false);
        token.setCreatedAt(LocalDateTime.now());

        passwordResetTokenRepository.save(token);

        // Tạm thời in OTP ra console để test bằng Postman cho đến khi có chức năng gửi mail.
        // Khi chạy production phải đặt PASSWORD_RESET_LOG_OTP=false vì OTP là dữ liệu nhạy cảm.
        if (logResetOtp) {
            log.info("Password reset OTP for {}: {}", user.getEmail(), otp);
        }

        return new MessageResponse("A reset code will be sent if the email exists");
    }

    @Override
    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new AppException(
                        "AUTH_EMAIL_NOT_FOUND",
                        "Email không tồn tại",
                        HttpStatus.NOT_FOUND
                ));

        PasswordResetToken token = passwordResetTokenRepository
                .findTopByUserAndOtpCodeAndUsedFalseOrderByCreatedAtDesc(
                        user,
                        request.getOtpCode().trim()
                )
                .orElseThrow(() -> new AppException(
                        "AUTH_INVALID_OTP",
                        "Mã OTP không hợp lệ",
                        HttpStatus.BAD_REQUEST
                ));

        if (token.getExpiredAt().isBefore(LocalDateTime.now())) {
            throw new AppException(
                    "AUTH_OTP_EXPIRED",
                    "Mã OTP đã hết hạn",
                    HttpStatus.BAD_REQUEST
            );
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());

        token.setUsed(true);

        userRepository.save(user);
        passwordResetTokenRepository.save(token);

        return new MessageResponse("Đổi mật khẩu thành công");
    }



    private User authenticate(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailAndDeletedAtIsNull(normalizedEmail)
                .orElseThrow(() -> new AppException(
                        "AUTH_INVALID_CREDENTIALS",
                        "Email hoặc mật khẩu không đúng",
                        HttpStatus.UNAUTHORIZED
                ));

        if (isLegacyPlainPassword(user, request.getPassword())) {
            upgradePasswordToBCrypt(user, request.getPassword());
            return user;
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AppException(
                    "AUTH_INVALID_CREDENTIALS",
                    "Email hoặc mật khẩu không đúng",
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



}
