package com.bank.banking.model.entitys.User;

import com.bank.banking.enums.Role;
import com.bank.banking.enums.UserStatus;
import com.bank.banking.model.entitys.Account.AccountEntity;
import com.bank.banking.model.entitys.base.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "User",schema = "banking")
public class UserEntity extends BaseAuditEntity<Long> {

    // BaseAuditEntity declares "id" as @Id without @GeneratedValue, and Hibernate
    // does not allow a subclass to "respecify" a generation strategy for an
    // attribute already mapped as @Id by a @MappedSuperclass. So instead of
    // annotating a new @GeneratedValue here (which fails at startup), we assign
    // the id ourselves before insert - the same manual-assignment pattern
    // AccountEntity/TransactionEntity already use for their String UUID ids.
    @PrePersist
    private void ensureId() {
        if (getId() == null) {
            setId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
        }
    }

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false,length = 50)
    private String fullName;

    @Column(unique = true)
    private String phoneNumber;

    @Column(unique = true)
    private String nationalId;

    @Enumerated(EnumType.STRING)
    private Role role = Role.CUSTOMER;

    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.ACTIVE;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AccountEntity> accounts = new ArrayList<>();

}
