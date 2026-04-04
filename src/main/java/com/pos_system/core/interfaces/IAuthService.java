package com.pos_system.core.interfaces;

import com.pos_system.core.dtos.auth.AuthResponse;
import com.pos_system.core.dtos.auth.RegisterRequest;
import com.pos_system.core.entities.User;

public interface IAuthService {
    AuthResponse login(String username, String password);
    void register(RegisterRequest registerRequest);
    void forgotPassword(String email);
    void verifyOtp(String email, String otp);
    String refreshToken(String refreshToken);
    void logout(String refreshToken);
    User getMe(String token);
}
