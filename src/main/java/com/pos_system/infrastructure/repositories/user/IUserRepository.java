package com.pos_system.infrastructure.repositories.user;

import java.util.Optional;

import com.pos_system.core.entities.User;
import com.pos_system.infrastructure.repositories.BaseRepository;

public interface IUserRepository extends BaseRepository<User, Long> {
	Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}
