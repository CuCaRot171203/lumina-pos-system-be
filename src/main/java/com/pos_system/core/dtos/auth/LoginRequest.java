package com.pos_system.core.dtos.auth;

import lombok.Getter;
import lombok.Setter;

/**
 * Login request
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@Getter
@Setter
public class LoginRequest {
    /**
     * Username
     * 
     * @author TungNT
     * @since 28/03/2026
     * @version 1.0
     */
    private String username;

    /**
     * Password
     * 
     * @author TungNT
     * @since 28/03/2026
     * @version 1.0
     */
    private String password;
}
