package com.bank.banking.controller.backend;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/accounts")
@Tag(name = "Accounts", description = "Bank account management")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
class AccountController {

    @PostMapping
    @Operation(summary = "Open a new bank account")
    public ResponseEntity<?> createAccount() {
        // body: { accountType: SAVINGS|CHECKING|FIXED_DEPOSIT, currency, dailyLimit }
        // Returns the new account with generated account number
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("endpoint", "POST /api/v1/accounts",
                        "body", "{ accountType, currency, dailyLimit }"));
    }

    @GetMapping
    @Operation(summary = "List my accounts")
    public ResponseEntity<?> getMyAccounts() {
        // Returns all accounts owned by current user
        return ResponseEntity.ok(Map.of("endpoint", "GET /api/v1/accounts"));
    }

    @GetMapping("/{accountNumber}")
    @Operation(summary = "Get account details by account number")
    public ResponseEntity<?> getAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(Map.of("endpoint", "GET /api/v1/accounts/" + accountNumber));
    }

    @GetMapping("/{accountNumber}/balance")
    @Operation(summary = "Get current balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountNumber) {
        // Returns: { accountNumber, balance, currency, availableBalance }
        return ResponseEntity.ok(Map.of("endpoint", "GET /api/v1/accounts/" + accountNumber + "/balance"));
    }

    @PutMapping("/{accountNumber}")
    @Operation(summary = "Update account settings (daily limit, etc.)")
    public ResponseEntity<?> updateAccount(@PathVariable String accountNumber) {
        // body: { dailyLimit }
        return ResponseEntity.ok(Map.of("endpoint", "PUT /api/v1/accounts/" + accountNumber,
                "body", "{ dailyLimit }"));
    }

    @PostMapping("/{accountNumber}/freeze")
    @Operation(summary = "Freeze account")
    public ResponseEntity<?> freezeAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(Map.of("endpoint", "POST /api/v1/accounts/" + accountNumber + "/freeze"));
    }

    @PostMapping("/{accountNumber}/unfreeze")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TELLER')")
    @Operation(summary = "[ADMIN/TELLER] Unfreeze account")
    public ResponseEntity<?> unfreezeAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(Map.of("endpoint", "POST /api/v1/accounts/" + accountNumber + "/unfreeze"));
    }

    @DeleteMapping("/{accountNumber}")
    @Operation(summary = "Close account (balance must be zero)")
    public ResponseEntity<?> closeAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(Map.of("endpoint", "DELETE /api/v1/accounts/" + accountNumber));
    }
}
