package com.bank.banking.controller.backend;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Register, login, and token management")
@RequiredArgsConstructor
class AuthController {

    @PostMapping("/register")
    @Operation(summary = "Register a new customer")
    public ResponseEntity<?> register() {
        // AuthService.register(request)
        // Returns AuthDto.AuthResponse with tokens + user info
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "POST /api/v1/auth/register",
                        "body", "{ email, password, fullName, phoneNumber, nationalId }"));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and receive JWT tokens")
    public ResponseEntity<?> login() {
        // AuthService.login(email, password)
        // Returns: { accessToken, refreshToken, tokenType: 'Bearer', expiresIn, user }
        return ResponseEntity.ok(Map.of("message", "POST /api/v1/auth/login",
                "body", "{ email, password }"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token using refresh token")
    public ResponseEntity<?> refresh() {
        return ResponseEntity.ok(Map.of("message", "POST /api/v1/auth/refresh",
                "body", "{ refreshToken }"));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout (invalidates refresh token)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(Map.of("message", "POST /api/v1/auth/logout"));
    }
}

