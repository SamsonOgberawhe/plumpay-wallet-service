package com.excelabs.walletservice.serviceImpl;

import com.excelabs.walletservice.entity.Wallet;
import com.excelabs.walletservice.enums.WalletStatus;
import com.excelabs.walletservice.exception.WalletAlreadyExistsException;
import com.excelabs.walletservice.exception.WalletNotFoundException;
import com.excelabs.walletservice.payloads.request.CreateWalletRequest;
import com.excelabs.walletservice.payloads.request.WalletTransferRequest;
import com.excelabs.walletservice.payloads.response.WalletResponse;
import com.excelabs.walletservice.payloads.response.WalletTransactionResponse;
import com.excelabs.walletservice.repository.WalletRepository;
import com.excelabs.walletservice.service.WalletService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.UUID;

public class WalletServiceImpl implements WalletService {

    @Autowired
    WalletRepository walletRepository;


    @Override
    @Transactional
    public WalletResponse createWallet(CreateWalletRequest request) {

        if (walletRepository.existsByUserIdAndCurrency(request.getUserId(), request.getCurrency())) {
            throw new WalletAlreadyExistsException(
                    "Wallet already exists for this user and currency");
        }

        OffsetDateTime now = OffsetDateTime.now();

        Wallet wallet = new Wallet();
        wallet.setUserId(request.getUserId());
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setReservedBalance(BigDecimal.ZERO);
        wallet.setCurrency(request.getCurrency().toUpperCase());
        wallet.setStatus(WalletStatus.ACTIVE);
        wallet.setVersion(0L);
        wallet.setCreatedAt(now);
        wallet.setUpdatedAt(now);

        Wallet savedWallet = walletRepository.save(wallet);
        return WalletResponse.fromWallet(savedWallet);
    }

    @Override
    public WalletResponse getWallet(UUID walletId) {
        Wallet wallet =  walletRepository.findById(walletId).orElseThrow(() -> new WalletNotFoundException("Wallet with id not found"));
        return WalletResponse.fromWallet(wallet);
    }

    @Override
    public WalletResponse getCustomerWallet(UUID userId, String currency) {
        Wallet wallet = walletRepository.findByUserIdAndCurrency(userId, currency).orElseThrow(() -> new WalletNotFoundException("Wallet with id not found"));
        return WalletResponse.fromWallet(wallet);
    }

    @Override
    public BigDecimal getWalletBalance(UUID walletId) {
        return null;
    }

    @Override
    public BigDecimal getAvailableBalance(UUID walletId) {
        return null;
    }

    @Override
    public WalletTransactionResponse transfer(UUID senderWalletId, WalletTransferRequest request) {
        return null;
    }

    @Override
    public WalletTransactionResponse creditWallet(UUID walletId, BigDecimal amount, String reference, String description) {
        return null;
    }

    @Override
    public WalletTransactionResponse debitWallet(UUID walletId, BigDecimal amount, String reference, String description) {
        return null;
    }

    @Override
    public WalletTransactionResponse reserveFunds(UUID walletId, BigDecimal amount, String reference, String description) {
        return null;
    }

    @Override
    public WalletTransactionResponse completeReservedTransaction(String reference) {
        return null;
    }

    @Override
    public WalletTransactionResponse releaseReservedFunds(String reference) {
        return null;
    }

    @Override
    public WalletTransactionResponse getTransaction(String reference) {
        return null;
    }

    @Override
    public Page<WalletTransactionResponse> getWalletTransactions(UUID walletId, Pageable pageable) {
        return null;
    }

    @Override
    public WalletResponse freezeWallet(UUID walletId) {
        return null;
    }

    @Override
    public WalletResponse unfreezeWallet(UUID walletId) {
        return null;
    }
}
