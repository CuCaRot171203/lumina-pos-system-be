package com.pos_system.core.interfaces;

import com.pos_system.core.dtos.auth.AuthResponse;
import com.pos_system.core.entities.User;

public interface IAuthService {
    AuthResponse login(String username, String password);
    String refreshToken(String refreshToken);
    void logout(String refreshToken);
    User getMe(String token);
}
