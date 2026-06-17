package com.bank.banking.dtos;

import com.bank.banking.enums.AccountStatus;
import com.bank.banking.enums.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
class AccountDto {

    @Getter @Setter
    public static class CreateAccountRequest {
        @NotNull(message = "Account type is required")
        private AccountType accountType;

        @NotBlank
        private String currency;

        private BigDecimal dailyLimit;
    }

    @Getter @Builder
    public static class AccountResponse {
        private String id;
        private String accountNumber;
        private AccountType accountType;
        private BigDecimal balance;
        private BigDecimal dailyLimit;
        private String currency;
        private AccountStatus status;
        private String ownerName;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    public static class UpdateAccountRequest {
        private BigDecimal dailyLimit;
        private AccountStatus status;
    }
}
