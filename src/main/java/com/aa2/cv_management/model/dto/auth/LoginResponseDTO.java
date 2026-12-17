package com.aa2.cv_management.model.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponseDTO {

    private String token;
    private String tokenType;
    private long expiresIn;
    private Long personId;
    private boolean mustChangePassword;
}
