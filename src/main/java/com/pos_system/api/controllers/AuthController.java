package com.pos_system.api.controllers;

import com.pos_system.core.dtos.auth.AuthResponse;
import com.pos_system.core.dtos.auth.LoginRequest;
import com.pos_system.core.dtos.auth.RefreshTokenRequest;
import org.springframework.web.bind.annotation.*;

import com.pos_system.core.entities.User;
import com.pos_system.core.services.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	private final AuthService authService;
	
	/*
     * login API - đăng nhập hệ thống
     * @param: username, password (request param)
     * @return: accessToken, refreshToken
     */
	@PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request.getUsername(), request.getPassword());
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
        String token = authHeder.replace("Bearer", "");
        return authService.getMe(token);
    }
}
