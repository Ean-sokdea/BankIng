package com.bank.banking.model.entitys.Account;

import com.bank.banking.enums.AccountStatus;
import com.bank.banking.enums.AccountType;
import com.bank.banking.model.entitys.Transation.TransactionEntity;
import com.bank.banking.model.entitys.User.UserEntity;
import com.bank.banking.model.entitys.base.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "account", schema = "banking")
public class AccountEntity extends BaseAuditEntity<String> {

    @PrePersist
    private void ensureId() {
        if (getId() == null) {
            setId(UUID.randomUUID().toString());
        }
    }

    @Column(unique = true, nullable = false, length = 20)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType accountType;

    @Column(nullable = false, precision = 20, scale = 2)
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(precision = 20, scale = 2)
    @Builder.Default
    private BigDecimal dailyLimit = new BigDecimal("5000000");

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "USD";

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AccountStatus status = AccountStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity owner;

    @OneToMany(mappedBy = "fromAccount", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransactionEntity> sentTransactions = new ArrayList<>();

    @OneToMany(mappedBy = "toAccount", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransactionEntity> receivedTransactions = new ArrayList<>();
}