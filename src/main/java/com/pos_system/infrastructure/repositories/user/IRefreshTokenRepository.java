package com.pos_system.infrastructure.repositories.user;

import com.pos_system.core.entities.RefreshToken;
import com.pos_system.infrastructure.repositories.BaseRepository;

import java.util.Optional;

public interface IRefreshTokenRepository extends BaseRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByToken(String token);
}
