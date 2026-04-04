package com.pos_system.core.services.auth;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import com.pos_system.core.dtos.auth.AuthResponse;
import com.pos_system.core.dtos.auth.RegisterRequest;
import com.pos_system.core.dtos.email.EmailMessage;
import com.pos_system.core.entities.Role;
import com.pos_system.core.interfaces.IAuthService;
import com.pos_system.core.services.email.LoginAttemptService;
import com.pos_system.core.services.email.OtpService;
import com.pos_system.core.services.rabbitmq.EmailProducer;
import com.pos_system.infrastructure.repositories.user.IRoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pos_system.core.entities.RefreshToken;
import com.pos_system.core.entities.User;
import com.pos_system.infrastructure.repositories.user.IRefreshTokenRepository;
import com.pos_system.infrastructure.repositories.user.IUserRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {
	private final IUserRepository userRepository;
	private final IRefreshTokenRepository refreshTokenRepository;
	private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;
    private final OtpService otpService;
    private final EmailProducer emailProducer;
    private final IRoleRepository roleRepository;

	/*
     * login - xác thực user và tạo JWT + refresh token
     * @param: username, password
     * @return: access token (JWT)
     */
    public AuthResponse login(String username, String password) {
        if(loginAttemptService.isBlocked(username)){
            throw new RuntimeException("Too many attempts. Try later");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            loginAttemptService.loginFailed(username);
            throw new RuntimeException("Wrong password");
        }

        loginAttemptService.loginSuccess(username);

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .toList();

        String accessToken = jwtService.generateAccessToken(username, roles);
        String refreshToken = jwtService.generateRefreshToken(username);

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setToken(refreshToken);
        rt.setExpiredAt(LocalDateTime.now().plusDays(7));

        refreshTokenRepository.save(rt);

        return new AuthResponse(accessToken, refreshToken);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));
    }

    public void register(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());

        Role role = roleRepository.findByName("USER")
                        .orElseThrow(() -> new RuntimeException("Role not found"));

        user.setRoles(Set.of(role));

        userRepository.save(user);

        // 🔥 gửi mail cảm ơn qua RabbitMQ
        emailProducer.sendEmail(
                new EmailMessage(
                        request.getEmail(),
                        "Welcome to POS System 🎉",
                        "Cảm ơn bạn đã đăng ký hệ thống!"
                )
        );
    }

    public void forgotPassword(String email) {
        User user = getUserByEmail(email);

        String otp = String.format("%06d", new Random().nextInt(999999));

        otpService.saveOtp(email, otp);

        emailProducer.sendEmail(
                new EmailMessage(email, "OTP Code", "Your OTP: " + otp)
        );
    }

    public void verifyOtp(String email, String otp) {
        String savedOtp = otpService.getOtp(email);

        if(savedOtp == null || !savedOtp.equals(otp)){
            throw new RuntimeException("Invalid OTP");
        }

        String newPassword = UUID.randomUUID().toString().substring(0, 8);

        User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new RuntimeException("Email not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        otpService.deleteOtp(email);

        emailProducer.sendEmail(
                new EmailMessage(email, "New Password", newPassword)
        );
    }

    // Generate new access token
    @Override
	public String refreshToken(String refreshToken) {
        // Find refresh token
        RefreshToken rt = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        // Get username from token
        String username = jwtService.extractUsername(rt.getToken());

        // Get user and role from DB
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .toList();

        // Generate new access token
        return jwtService.generateAccessToken(username, roles);
    }

    // Logout to remove refreshToken
    @Override
    public void logout(String refreshToken) {
        refreshTokenRepository.deleteByToken(refreshToken);
    }

    //Method Get me - get user info from token
    @Override
    public User getMe(String token) {
        String username = jwtService.extractUsername(token);

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
