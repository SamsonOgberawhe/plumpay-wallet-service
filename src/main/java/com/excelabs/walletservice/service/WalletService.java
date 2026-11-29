package com.excelabs.walletservice.service;

import com.excelabs.walletservice.payloads.request.CreateWalletRequest;
import com.excelabs.walletservice.payloads.request.WalletTransferRequest;
import com.excelabs.walletservice.payloads.response.WalletResponse;
import com.excelabs.walletservice.payloads.response.WalletTransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletService {

    // Wallet management
    WalletResponse createWallet(CreateWalletRequest request);

    WalletResponse getWallet(UUID walletId);

    WalletResponse getCustomerWallet(UUID customerId, String currency);

    // Balance enquiry
    BigDecimal getWalletBalance(UUID walletId);

    BigDecimal getAvailableBalance(UUID walletId);

    // Internal wallet transfers
    WalletTransactionResponse transfer(
            UUID senderWalletId,
            WalletTransferRequest request
    );

    // Wallet funding
    WalletTransactionResponse creditWallet(
            UUID walletId,
            BigDecimal amount,
            String reference,
            String description
    );

    // Wallet debit
    WalletTransactionResponse debitWallet(
            UUID walletId,
            BigDecimal amount,
            String reference,
            String description
    );

    // External payment reservation
    WalletTransactionResponse reserveFunds(
            UUID walletId,
            BigDecimal amount,
            String reference,
            String description
    );

    WalletTransactionResponse completeReservedTransaction(
            String reference
    );

    WalletTransactionResponse releaseReservedFunds(
            String reference
    );

    // Transaction history
    WalletTransactionResponse getTransaction(String reference);

    Page<WalletTransactionResponse> getWalletTransactions(
            UUID walletId,
            Pageable pageable
    );

    // Wallet status management
    WalletResponse freezeWallet(UUID walletId);

    WalletResponse unfreezeWallet(UUID walletId);
}
