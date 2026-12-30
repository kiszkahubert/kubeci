package com.kiszka.pipeline.users;

import lombok.Data;

@Data
public class AuthenticationResponse {
    private String token;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long expiresAt;
    private String userEmail;
    private Role userRole;
}