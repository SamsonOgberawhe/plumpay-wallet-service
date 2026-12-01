package com.excelabs.walletservice.repository;

import com.excelabs.walletservice.entity.WalletLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface WalletLedgerRepository extends JpaRepository<WalletLedger, UUID> {

}
