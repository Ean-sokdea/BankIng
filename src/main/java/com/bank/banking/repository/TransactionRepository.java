package com.bank.banking.repository;

import com.bank.banking.model.entitys.Transation.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {
    Optional<TransactionEntity> findByReferenceNumber(String referenceNumber);

    @Query("""
        SELECT t FROM TransactionEntity t
        WHERE t.fromAccount.id = :accountId OR t.toAccount.id = :accountId
        ORDER BY t.createdDate DESC
        """)
    Page<TransactionEntity> findByAccountId(@Param("accountId") String accountId, Pageable pageable);

    @Query("""
        SELECT t FROM TransactionEntity t
        WHERE (t.fromAccount.id = :accountId OR t.toAccount.id = :accountId)
        AND t.createdDate BETWEEN :from AND :to
        ORDER BY t.createdDate DESC
        """)
    Page<TransactionEntity> findByAccountIdAndDateRange(
            @Param("accountId") String accountId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM TransactionEntity t
        WHERE t.fromAccount.id = :accountId
        AND t.type = 'WITHDRAWAL'
        AND t.status = 'COMPLETED'
        AND t.createdDate >= :since
        """)
    BigDecimal sumWithdrawalsForAccountSince(
            @Param("accountId") String accountId,
            @Param("since") LocalDateTime since);
}
