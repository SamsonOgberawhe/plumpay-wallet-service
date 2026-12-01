package com.excelabs.walletservice.repository;

import com.excelabs.walletservice.entity.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, UUID> {

    Optional<WalletTransaction> findByReference(String reference);
    Page<WalletTransaction> findAllById(UUID walletId, Pageable pageable);
    boolean existsByReference(String reference);
}
