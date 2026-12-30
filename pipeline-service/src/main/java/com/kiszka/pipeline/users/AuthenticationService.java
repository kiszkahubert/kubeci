package com.kiszka.pipeline.users;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthenticationResponse register(RegisterRequest request) {
        log.info("Registering user: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("User with email " + request.getEmail() + " already exists");
        }

        Role role = request.getRole() == null ? Role.VIEWER : request.getRole();
        if (role == Role.ADMIN || role == Role.RUNNER) {
            throw new RoleNotAllowedException("Role " + role + " cannot be assigned during registration");
        }

        User user = new User();
        user.setFirstname(request.getFirstname());
        user.setLastname(request.getLastname());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        User savedUser = userRepository.save(user);
        return buildResponse(savedUser);
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        log.info("Authenticating user: {}", request.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (DisabledException e) {
            throw new AccountDisabledException("Account " + request.getEmail() + " is disabled");
        } catch (AuthenticationException e) {
            log.warn("Authentication failed for {}: {}", request.getEmail(), e.getMessage());
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmailAndEnabledTrue(request.getEmail())
                .orElseThrow(() -> new AccountDisabledException("Account " + request.getEmail() + " is disabled"));

        return buildResponse(user);
    }

    public AuthenticationResponse refreshToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new InvalidTokenException("Authorization header must contain 'Bearer <refresh token>'");
        }

        String refreshToken = authHeader.substring(7);

        if (!jwtService.isTokenValid(refreshToken)) {
            throw new InvalidTokenException("Refresh token is invalid or expired");
        }

        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmailAndEnabledTrue(email)
                .orElseThrow(() -> new InvalidTokenException("User from refresh token does not exist or is disabled"));

        if (!jwtService.validateToken(refreshToken, user)) {
            throw new InvalidTokenException("Refresh token is invalid or expired");
        }

        log.info("Refreshing tokens for user: {}", email);
        return buildResponse(user);
    }

    private AuthenticationResponse buildResponse(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("firstname", user.getFirstname());
        claims.put("lastname", user.getLastname());

        String token = jwtService.generateToken(user, claims);
        String refreshToken = jwtService.generateRefreshToken(user);

        AuthenticationResponse response = new AuthenticationResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setExpiresAt(Instant.now().plusSeconds(jwtService.getExpiration()).getEpochSecond());
        response.setUserEmail(user.getEmail());
        response.setUserRole(user.getRole());
        return response;
    }
}