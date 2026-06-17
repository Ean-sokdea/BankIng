package com.bank.banking.model.entitys.Transation;

import com.bank.banking.enums.TransactionStatus;
import com.bank.banking.enums.TransactionType;
import com.bank.banking.model.entitys.Account.AccountEntity;
import com.bank.banking.model.entitys.base.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Builder
@Table(name = "transaction", schema = "banking")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TransactionEntity extends BaseAuditEntity<String> {

    @PrePersist
    private void ensureId() {
        if (getId() == null) {
            setId(UUID.randomUUID().toString());
        }
    }

    @Column(unique = true, nullable = false, length = 50)
    private String referenceNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 20, scale = 2)
    private BigDecimal amount;

    @Column(precision = 20, scale = 2)
    private BigDecimal fee;

    @Column(nullable = false)
    @Builder.Default
    private String currency = "USD";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private AccountEntity fromAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private AccountEntity toAccount;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TransactionStatus status = TransactionStatus.PENDING;

    private String description;
    private String channel;
    private String ipAddress;

    @Column(precision = 20, scale = 2)
    private BigDecimal balanceBefore;

    @Column(precision = 20, scale = 2)
    private BigDecimal balanceAfter;

}
