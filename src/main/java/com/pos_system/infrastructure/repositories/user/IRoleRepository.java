package com.pos_system.infrastructure.repositories.user;

import com.pos_system.core.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRoleRepository extends JpaRepository<Role, Long> {
}
