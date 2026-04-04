package com.pos_system.core.services.role;

import com.pos_system.core.entities.UserRole;
import com.pos_system.infrastructure.repositories.user.IUserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserRoleService {
    private final IUserRoleRepository userRoleRepository;

    public UserRole assign(Long userId, Long roleId){
        UserRole ur = new UserRole();
        ur.setRoleId(roleId);
        ur.setUserId(userId);

        return userRoleRepository.save(ur);
    }

    public void remove(Long userId, Long roleId) {
        userRoleRepository.deleteByUserIdAndRoleId(userId, roleId);
    }
}
