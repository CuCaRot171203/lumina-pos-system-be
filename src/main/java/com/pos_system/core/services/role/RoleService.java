package com.pos_system.core.services.role;

import com.pos_system.core.entities.Role;
import com.pos_system.infrastructure.repositories.user.IRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final IRoleRepository roleRepository;

    public List<Role> getAll() {
        return roleRepository.findAll();
    }

    public Role create(Role role){
        return roleRepository.save(role);
    }
}
