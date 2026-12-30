package com.kiszka.pipeline.users;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthenticationRequest {

    @Schema(description = "User email used as login", example = "admin@kubeci.local")
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    @Schema(description = "User password", example = "Admin123!")
    @NotBlank(message = "Password is required")
    private String password;
}