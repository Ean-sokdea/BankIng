package com.bank.banking.controller.backend;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User profile management")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
class UserController {

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<?> getMyProfile() {
        // Returns full user profile with linked accounts
        return ResponseEntity.ok(Map.of("endpoint", "GET /api/v1/users/me"));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<?> updateProfile() {
        // body: { fullName, phoneNumber }
        return ResponseEntity.ok(Map.of("endpoint", "PUT /api/v1/users/me",
                "body", "{ fullName, phoneNumber }"));
    }

    @PostMapping("/me/change-password")
    @Operation(summary = "Change password")
    public ResponseEntity<?> changePassword() {
        // body: { currentPassword, newPassword }
        return ResponseEntity.ok(Map.of("endpoint", "POST /api/v1/users/me/change-password",
                "body", "{ currentPassword, newPassword }"));
    }

    // Admin endpoints
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] List all users")
    public ResponseEntity<?> listUsers(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(Map.of("endpoint", "GET /api/v1/users?page=0&size=20"));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Get user by ID")
    public ResponseEntity<?> getUserById(@PathVariable String userId) {
        return ResponseEntity.ok(Map.of("endpoint", "GET /api/v1/users/" + userId));
    }

    @PutMapping("/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Update user status")
    public ResponseEntity<?> updateUserStatus(@PathVariable String userId) {
        // body: { status: ACTIVE | INACTIVE | SUSPENDED }
        return ResponseEntity.ok(Map.of("endpoint", "PUT /api/v1/users/" + userId + "/status",
                "body", "{ status: ACTIVE|INACTIVE|SUSPENDED }"));
    }
}

