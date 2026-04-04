package com.pos_system.api.controllers.auth;

import com.pos_system.core.dtos.auth.AuthResponse;
import com.pos_system.core.dtos.auth.LoginRequest;
import com.pos_system.core.dtos.auth.RefreshTokenRequest;
import com.pos_system.core.dtos.auth.RegisterRequest;
import com.pos_system.core.entities.Role;
import com.pos_system.core.services.auth.JwtService;
import com.pos_system.core.services.email.LoginAttemptService;
import com.pos_system.infrastructure.repositories.user.IUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.pos_system.core.entities.User;
import com.pos_system.core.services.auth.AuthService;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	private final AuthService authService;
    private final LoginAttemptService loginAttemptService;
    private final JwtService jwtService;
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
	
	/*
     * login API - đăng nhập hệ thống
     * @param: username, password (request param)
     * @return: accessToken, refreshToken
     */
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request.getUsername(),  request.getPassword());
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {
        authService.register(request);
        return "Register success";
    }

    @PostMapping("/forgot-password")
    public String forgot(@RequestParam String email){
        authService.forgotPassword(email);
        return "OTP sent";
    }

    @PostMapping("/verify-otp")
    public String verify(@RequestParam String email,
                         @RequestParam String otp) {
        authService.verifyOtp(email, otp);
        return "Password reset";
    }

    /**
     * Get refresh token
     * @param request
     * @return new accessToken
     */
    @PostMapping("/refresh-token")
    public String refresh(@RequestBody RefreshTokenRequest request) {
        return authService.refreshToken(request.getRefreshToken());
    }

    /**
     * logout method
     * @param request
     * @return
     */
    @PostMapping("/logout")
    public String logout(@RequestBody RefreshTokenRequest request) {
        authService.logout(request.getRefreshToken());
        return "Logged out successfully";
    }

    /**
     * get me information
     * @param authHeder
     * @return information of user
     */
    @GetMapping("/me")
    public User me(@RequestHeader("Authorization") String authHeder) {
        String token = authHeder.replace("Bearer ", "").trim();
        return authService.getMe(token);
    }
}
