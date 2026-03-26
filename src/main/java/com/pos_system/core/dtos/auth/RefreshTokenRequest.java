package com.pos_system.core.dtos.auth;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RefreshTokenRequest {
    private String refreshToken;
}
