package com.kiszka.pipeline.users;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    @Tag(name = "authentication", description = "Registration, login and token refresh")
    @Operation(
            summary = "Register new user",
            description = "Creates a user account and returns tokens. Role can be VIEWER (default) or DEVELOPER"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User registered",
                    content = {
                            @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = AuthenticationResponse.class)
                            )}
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation of request data failed",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Role ADMIN cannot be chosen during registration",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "User with given email already exists",
                    content = @Content
            )
    })
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authenticationService.register(request));
    }

    @PostMapping("/authenticate")
    @Tag(name = "authentication")
    @Operation(
            summary = "Log in",
            description = "Checks email and password and returns an access token and a refresh token"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User authenticated",
                    content = {
                            @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = AuthenticationResponse.class)
                            )}
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation of request data failed",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid email or password",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Account is disabled",
                    content = @Content
            )
    })
    public ResponseEntity<AuthenticationResponse> authenticate(@Valid @RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }

    @PostMapping("/refresh-token")
    @Tag(name = "authentication")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Refresh tokens",
            description = "Returns a new access token and refresh token. Send the REFRESH token in the Authorization header"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Tokens refreshed",
                    content = {
                            @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = AuthenticationResponse.class)
                            )}
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Refresh token is missing, invalid or expired",
                    content = @Content
            )
    })
    public ResponseEntity<AuthenticationResponse> refreshToken(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authHeader)
    {
        return ResponseEntity.ok(authenticationService.refreshToken(authHeader));
    }
}