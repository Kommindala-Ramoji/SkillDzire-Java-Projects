package com.skilldezire.ems.controller;

import com.skilldezire.ems.config.JwtUtil;
import com.skilldezire.ems.dto.AuthResponse;
import com.skilldezire.ems.dto.LoginRequest;
import com.skilldezire.ems.dto.RegisterRequest;
import com.skilldezire.ems.model.User;
import com.skilldezire.ems.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing user registration and JWT login endpoints.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User registration and JWT authentication endpoints")
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    /**
     * Registers a new user account and returns a signed JWT.
     *
     * @param request validated registration payload
     * @return HTTP 201 with {@link AuthResponse}
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new account and returns a JWT token")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        User savedUser = userService.registerUser(request, passwordEncoder);
        String token = jwtUtil.generateToken(savedUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(buildAuthResponse(savedUser, token));
    }

    /**
     * Authenticates a user by username and password and issues a JWT.
     *
     * @param request validated login credentials
     * @return HTTP 200 with {@link AuthResponse}
     */
    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Validates credentials and returns a JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User authenticatedUser = (User) authentication.getPrincipal();
        String token = jwtUtil.generateToken(authenticatedUser);
        return ResponseEntity.ok(buildAuthResponse(authenticatedUser, token));
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .expiresInMs(jwtUtil.getExpirationMs())
                .build();
    }
}
