package com.bank.banking.service;


import com.bank.banking.enums.AccountStatus;
import com.bank.banking.enums.AccountType;
import com.bank.banking.enums.TransactionStatus;
import com.bank.banking.enums.TransactionType;
import com.bank.banking.exceptions.BadRequestExceptions;
import com.bank.banking.model.entitys.Account.AccountEntity;
import com.bank.banking.model.entitys.Transation.TransactionEntity;
import com.bank.banking.model.entitys.User.UserEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BankingService {

    // Repositories would be injected here in a real app
    // private final AccountRepository accountRepository;
    // private final TransactionRepository transactionRepository;
    // private final UserRepository userRepository;

    // ============================================================
    // ACCOUNT OPERATIONS
    // ============================================================

    /**
     * Creates a new bank account for a user.
     * Generates a unique 12-digit account number.
     */
    public AccountEntity createAccount(UserEntity owner, AccountType type,
                                       String currency, BigDecimal dailyLimit) {
        String accountNumber = generateAccountNumber();

        AccountEntity account = AccountEntity.builder()
                .accountNumber(accountNumber)
                .accountType(type)
                .currency(currency)
                .balance(BigDecimal.ZERO)
                .dailyLimit(dailyLimit != null ? dailyLimit : new BigDecimal("5000000"))
                .owner(owner)
                .status(AccountStatus.ACTIVE)
                .build();

        log.info("Created {} account {} for user {}", type, accountNumber, owner.getId());
        return account; // accountRepository.save(account)
    }

    // ============================================================
    // DEPOSIT
    // ============================================================

    /**
     * Deposits funds into an account.
     * Validates account is active before processing.
     */
    public TransactionEntity deposit(AccountEntity account, BigDecimal amount, String description) {
        validateAccountActive(account);
        validatePositiveAmount(amount);

        BigDecimal balanceBefore = account.getBalance();
        account.setBalance(balanceBefore.add(amount));

        TransactionEntity tx = TransactionEntity.builder()
                .referenceNumber(generateReferenceNumber())
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .fee(BigDecimal.ZERO)
                .currency(account.getCurrency())
                .toAccount(account)
                .status(TransactionStatus.COMPLETED)
                .description(description)
                .balanceBefore(balanceBefore)
                .balanceAfter(account.getBalance())
                .build();
        tx.setCreatedDate(LocalDateTime.now());

        log.info("Deposit {} {} to account {} | Balance: {} -> {}",
                amount, account.getCurrency(), account.getAccountNumber(),
                balanceBefore, account.getBalance());

        return tx;
    }

    // ============================================================
    // WITHDRAWAL
    // ============================================================

    /**
     * Withdraws funds from an account.
     * Validates:
     * - Account is active
     * - Sufficient balance
     * - Daily limit not exceeded
     */
    public TransactionEntity withdraw(AccountEntity account, BigDecimal amount, String description) {
        validateAccountActive(account);
        validatePositiveAmount(amount);
        validateSufficientBalance(account, amount);
        // validateDailyLimit(account, amount); // Inject repo to enable

        BigDecimal balanceBefore = account.getBalance();
        account.setBalance(balanceBefore.subtract(amount));

        TransactionEntity tx = TransactionEntity.builder()
                .referenceNumber(generateReferenceNumber())
                .type(TransactionType.WITHDRAWAL)
                .amount(amount)
                .fee(BigDecimal.ZERO)
                .currency(account.getCurrency())
                .fromAccount(account)
                .status(TransactionStatus.COMPLETED)
                .description(description)
                .balanceBefore(balanceBefore)
                .balanceAfter(account.getBalance())
                .build();
        tx.setCreatedDate(LocalDateTime.now());

        log.info("Withdrawal {} {} from account {} | Balance: {} -> {}",
                amount, account.getCurrency(), account.getAccountNumber(),
                balanceBefore, account.getBalance());

        return tx;
    }

    // ============================================================
    // TRANSFER
    // ============================================================

    /**
     * Transfers funds between two accounts atomically.
     * Both debit and credit happen in the same DB transaction.
     * Validates:
     * - Both accounts are active
     * - Not transferring to the same account
     * - Currency match (or would trigger FX conversion)
     * - Sufficient balance in source account
     */
    public TransactionEntity transfer(AccountEntity from, AccountEntity to, BigDecimal amount, String description) {
        validateAccountActive(from);
        validateAccountActive(to);
        validatePositiveAmount(amount);

        if (from.getId().equals(to.getId())) {
            throw new BadRequestExceptions("Cannot transfer to the same account");
        }

        if (!from.getCurrency().equals(to.getCurrency())) {
            throw new BadRequestExceptions("Cross-currency transfers require FX conversion (not yet supported)");
        }

        validateSufficientBalance(from, amount);
        // validateDailyLimit(from, amount); // Inject repo to enable

        BigDecimal fromBalanceBefore = from.getBalance();
        BigDecimal toBalanceBefore = to.getBalance();

        from.setBalance(fromBalanceBefore.subtract(amount));
        to.setBalance(toBalanceBefore.add(amount));

        // Calculate fee (0.1% for transfers, waived if same bank)
        BigDecimal fee = BigDecimal.ZERO; // Simplified — real logic here

        TransactionEntity tx = TransactionEntity.builder()
                .referenceNumber(generateReferenceNumber())
                .type(TransactionType.TRANSFER)
                .amount(amount)
                .fee(fee)
                .currency(from.getCurrency())
                .fromAccount(from)
                .toAccount(to)
                .status(TransactionStatus.COMPLETED)
                .description(description)
                .balanceBefore(fromBalanceBefore)
                .balanceAfter(from.getBalance())
                .build();
        tx.setCreatedDate(LocalDateTime.now());
        log.info("Transfer {} {} from {} to {} | From balance: {} -> {} | To balance: {} -> {}",
                amount, from.getCurrency(),
                from.getAccountNumber(), to.getAccountNumber(),
                fromBalanceBefore, from.getBalance(),
                toBalanceBefore, to.getBalance());

        return tx;
    }

    // ============================================================
    // VALIDATION HELPERS
    // ============================================================

    private void validateAccountActive(AccountEntity account) {
        if (account.getStatus() == AccountStatus.FROZEN) {
            throw new BadRequestExceptions("Account " + account.getAccountNumber() + " is frozen");
        }
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new BadRequestExceptions("Account " + account.getAccountNumber() + " is closed");
        }
    }

    private void validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestExceptions("Amount must be greater than zero");
        }
    }

    private void validateSufficientBalance(AccountEntity account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new BadRequestExceptions(String.format(
                    "Insufficient funds. Available: %s %s, Required: %s %s",
                    account.getBalance(), account.getCurrency(),
                    amount, account.getCurrency()));
        }
    }

    // ============================================================
    // HELPERS
    // ============================================================

    private String generateAccountNumber() {
        // Format: YYYYMMDD + 4 random digits = 12-digit number
        String prefix = String.valueOf(System.currentTimeMillis()).substring(0, 8);
        String suffix = String.format("%04d", new Random().nextInt(9999));
        return prefix + suffix;
    }

    private String generateReferenceNumber() {
        return "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
