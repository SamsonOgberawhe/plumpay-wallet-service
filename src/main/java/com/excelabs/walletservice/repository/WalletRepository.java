package com.excelabs.walletservice.repository;

import com.excelabs.walletservice.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    boolean existsByUserIdAndCurrency(UUID userId, String currency);
    Optional<Wallet> findByUserIdAndCurrency(UUID userId, String currency);

}
