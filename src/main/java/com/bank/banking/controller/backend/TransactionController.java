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
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transactions", description = "Deposits, withdrawals, and transfers")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
class TransactionController {

    @PostMapping("/deposit")
    @Operation(summary = "Deposit funds into an account")
    public ResponseEntity<?> deposit() {
        // body: { accountNumber, amount, description }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("endpoint", "POST /api/v1/transactions/deposit",
                        "body", "{ accountNumber, amount, description }"));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw funds from an account")
    public ResponseEntity<?> withdraw() {
        // body: { accountNumber, amount, description }
        // Validates: balance, daily limit, account status
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("endpoint", "POST /api/v1/transactions/withdraw",
                        "body", "{ accountNumber, amount, description }"));
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer funds between accounts")
    public ResponseEntity<?> transfer() {
        // body: { fromAccountNumber, toAccountNumber, amount, description }
        // Atomic: both debit + credit in one DB transaction
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("endpoint", "POST /api/v1/transactions/transfer",
                        "body", "{ fromAccountNumber, toAccountNumber, amount, description }"));
    }

    @GetMapping("/account/{accountNumber}")
    @Operation(summary = "Get transaction history for an account")
    public ResponseEntity<?> getHistory(@PathVariable String accountNumber,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "20") int size,
                                        @RequestParam(required = false) String from,
                                        @RequestParam(required = false) String to) {
        // Returns paginated transaction list with date filtering
        return ResponseEntity.ok(Map.of("endpoint",
                "GET /api/v1/transactions/account/" + accountNumber + "?page=0&size=20&from=&to="));
    }

    @GetMapping("/{referenceNumber}")
    @Operation(summary = "Get transaction by reference number")
    public ResponseEntity<?> getTransaction(@PathVariable String referenceNumber) {
        return ResponseEntity.ok(Map.of("endpoint", "GET /api/v1/transactions/" + referenceNumber));
    }

    @PostMapping("/{referenceNumber}/reverse")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Reverse a completed transaction")
    public ResponseEntity<?> reverseTransaction(@PathVariable String referenceNumber) {
        // Creates a compensating transaction
        return ResponseEntity.ok(Map.of("endpoint",
                "POST /api/v1/transactions/" + referenceNumber + "/reverse"));
    }
}

