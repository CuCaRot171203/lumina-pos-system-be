package com.pos_system.core.services;

import java.time.LocalDateTime;

import com.pos_system.core.dtos.auth.AuthResponse;
import com.pos_system.core.interfaces.IAuthService;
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

	/*
     * login - xác thực user và tạo JWT + refresh token
     * @param: username, password
     * @return: access token (JWT)
     */
    @Override
	public AuthResponse login(String username, String password) {
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Wrong password");
        }

        String accessToken = jwtService.generateAccessToken(username);
        String refreshToken = jwtService.generateRefreshToken(username);

        RefreshToken refresh = new RefreshToken();
        refresh.setUserId(user.getId());
        refresh.setToken(refreshToken);
        refresh.setExpiredAt(LocalDateTime.now().plusDays(7));

        refreshTokenRepository.save(refresh);

        return new AuthResponse(accessToken, refreshToken);
	}

    // Generate new access token
    @Override
	public String refreshToken(String refreshToken) {
        RefreshToken rt = refreshTokenRepository.findAll().stream()
                .filter(r -> r.getToken().equals(refreshToken))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        String username = jwtService.extractUsername(rt.getToken());

        return jwtService.generateAccessToken(username);
    }

    // Logout to remove refreshToken
    @Override
    public void logout(String refreshToken) {
        refreshTokenRepository.findAll().stream()
                .filter(r -> r.getToken().equals(refreshToken))
                .findFirst()
                .ifPresent(r -> refreshTokenRepository.delete(r));
    }

    //Method Get me - get user info from token
    @Override
    public User getMe(String token) {
        String username = jwtService.extractUsername(token);

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
