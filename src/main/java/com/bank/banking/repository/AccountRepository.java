package com.bank.banking.repository;

import com.bank.banking.enums.AccountStatus;
import com.bank.banking.enums.AccountType;
import com.bank.banking.model.entitys.Account.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, String> {
    Optional<AccountEntity> findByAccountNumber(String accountNumber);
    List<AccountEntity> findByOwnerIdAndStatus(Long ownerId, AccountStatus status);
    List<AccountEntity> findByOwnerId(Long ownerId);
    boolean existsByAccountNumber(String accountNumber);

    @Query("SELECT a FROM AccountEntity a WHERE a.owner.id = :ownerId AND a.accountType = :type")
    List<AccountEntity> findByOwnerIdAndType(@Param("ownerId") Long ownerId,
                                       @Param("type") AccountType type);
}
