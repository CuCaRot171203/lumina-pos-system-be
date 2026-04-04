package com.pos_system.infrastructure.repositories.user;

import com.pos_system.core.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IRoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String roleName);
}
