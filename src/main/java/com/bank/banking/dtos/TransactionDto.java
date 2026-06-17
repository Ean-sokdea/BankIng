package com.bank.banking.dtos;

import com.bank.banking.enums.TransactionStatus;
import com.bank.banking.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

class TransactionDto {

    @Getter @Setter
    public static class DepositRequest {
        @NotBlank
        private String accountNumber;

        @NotNull @DecimalMin("0.01")
        private BigDecimal amount;

        private String description;
    }

    @Getter @Setter
    public static class WithdrawRequest {
        @NotBlank
        private String accountNumber;

        @NotNull @DecimalMin("0.01")
        private BigDecimal amount;

        private String description;
    }

    @Getter @Setter
    public static class TransferRequest {
        @NotBlank
        private String fromAccountNumber;

        @NotBlank
        private String toAccountNumber;

        @NotNull
        @DecimalMin("0.01")
        private BigDecimal amount;

        @Size(max = 255)
        private String description;
    }

    @Getter @Builder
    public static class TransactionResponse {
        private String id;
        private String referenceNumber;
        private TransactionType type;
        private BigDecimal amount;
        private BigDecimal fee;
        private String currency;
        private String fromAccountNumber;
        private String toAccountNumber;
        private TransactionStatus status;
        private String description;
        private BigDecimal balanceBefore;
        private BigDecimal balanceAfter;
        private LocalDateTime createdAt;
        private LocalDateTime completedAt;
    }

    @Getter
    @Builder
    public static class TransactionPageResponse {
        private List<TransactionResponse> transactions;
        private long totalElements;
        private int totalPages;
        private int currentPage;
        private int pageSize;
    }
}
