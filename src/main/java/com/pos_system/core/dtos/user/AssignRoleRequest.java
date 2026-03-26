package com.pos_system.core.dtos.user;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AssignRoleRequest {
    private Long userId;
    private Long roleId;
}
