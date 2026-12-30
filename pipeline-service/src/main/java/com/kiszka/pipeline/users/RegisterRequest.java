package com.kiszka.pipeline.users;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @Schema(description = "First name", example = "John")
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must have between 2 and 50 characters")
    private String firstname;

    @Schema(description = "Last name", example = "Smith")
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must have between 2 and 50 characters")
    private String lastname;

    @Schema(description = "Email used as login (must be unique)", example = "john.smith@kubeci.local")
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 100, message = "Email must have at most 100 characters")
    private String email;

    @Schema(description = "Password (at least 8 characters)", example = "Secret123!")
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must have between 8 and 100 characters")
    private String password;

    @Schema(description = "Role: VIEWER or DEVELOPER (ADMIN cannot be chosen during registration). Default: VIEWER", example = "DEVELOPER")
    private Role role;
}