package com.pos_system.api.controllers.user;

import com.pos_system.core.dtos.user.AssignRoleRequest;
import com.pos_system.core.services.role.UserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-roles")
@RequiredArgsConstructor
public class UserRoleController {
    private final UserRoleService userRoleService;

    @PostMapping("/assign")
    public String assign(@RequestBody AssignRoleRequest request){
        userRoleService.assign(request.getUserId(), request.getRoleId());
        return "Assigned";
    }

    @DeleteMapping("/remove")
    public String remove(@RequestBody AssignRoleRequest request){
        userRoleService.remove(request.getUserId(), request.getRoleId());
        return "Removed";
    }
}
