package com.excelabs.walletservice.serviceImpl;

import com.excelabs.walletservice.entity.Wallet;
import com.excelabs.walletservice.entity.WalletTransaction;
import com.excelabs.walletservice.enums.WalletStatus;
import com.excelabs.walletservice.exception.WalletAlreadyExistsException;
import com.excelabs.walletservice.exception.WalletNotFoundException;
import com.excelabs.walletservice.exception.WalletTransactionNotFoundException;
import com.excelabs.walletservice.payloads.request.CreateWalletRequest;
import com.excelabs.walletservice.payloads.request.CreditWalletRequest;
import com.excelabs.walletservice.payloads.request.WalletTransferRequest;
import com.excelabs.walletservice.payloads.response.WalletResponse;
import com.excelabs.walletservice.payloads.response.WalletTransactionResponse;
import com.excelabs.walletservice.repository.WalletRepository;
import com.excelabs.walletservice.repository.WalletTransactionRepository;
import com.excelabs.walletservice.service.WalletService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class WalletServiceImpl implements WalletService {

    @Autowired
    WalletRepository walletRepository;

    @Autowired
    WalletTransactionRepository walletTransactionRepository;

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
        Wallet wallet =  walletRepository.findById(walletId).orElseThrow(() -> new WalletNotFoundException(String.format("Wallet with id %s not found", walletId)));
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
    public WalletTransactionResponse creditWallet(CreditWalletRequest request) {
        /* Check for idempotencyKey
         * validate the request
         *
         *  */


        return null;
    }

    @Override
    public WalletTransactionResponse debitWallet(UUID walletId, BigDecimal amount, String reference, String description) {
        /*
        * Debits a user's wallet completely
        * */
        return null;
    }

    @Override
    public WalletTransactionResponse reserveFunds(UUID walletId, BigDecimal amount, String reference, String description) {
        /**
         * this method removes the money from the user's wallet before making a transfer
         * sends the money from the apps ledger account
         * if the transfer is successful, then the wallet actual balance becomes the available balance. i.e the debit is completed
         * */
        return null;
    }

    @Override
    public WalletTransactionResponse completeReservedTransaction(String reference) {
        /*
        * this method completes a reserved transaction. Either reverses the reservation
        * by transferring the said amount back to the wallet or by completing the debit from the actual balance
        * */
        return null;
    }

    @Override
    public WalletTransactionResponse releaseReservedFunds(String reference) {
        return null;
    }

    @Override
    public WalletTransactionResponse getTransaction(String reference) {
        /*
        * returns a transaction by reference
        * */

        WalletTransaction walletTransaction = walletTransactionRepository.findByReference(reference).orElseThrow(() -> new WalletTransactionNotFoundException(String.format("Wallet Transaction with reference %s not found", reference)));
        return WalletTransactionResponse.fromEntity(walletTransaction);
    }

    @Override
    public Page<WalletTransactionResponse> getWalletTransactions(UUID walletId, Pageable pageable) {
        List<WalletTransactionResponse> list = walletTransactionRepository.findAllById(walletId, pageable)
                .getContent().stream().map(WalletTransactionResponse::fromEntity).toList();
        return new PageImpl<>(list, pageable, list.size());
    }

    @Override
    public WalletResponse freezeWallet(UUID walletId) {
        Wallet wallet = walletRepository.findById(walletId).orElseThrow(() -> new WalletTransactionNotFoundException(String.format("Wallet with id %s not found", walletId)));
        wallet.setStatus(WalletStatus.FROZEN);
        wallet = walletRepository.save(wallet);
        return WalletResponse.fromWallet(wallet);
    }

    @Override
    public WalletResponse unfreezeWallet(UUID walletId) {
        Wallet wallet = walletRepository.findById(walletId).orElseThrow(() -> new WalletTransactionNotFoundException(String.format("Wallet with id %s not found", walletId)));
        wallet.setStatus(WalletStatus.ACTIVE);
        wallet = walletRepository.save(wallet);
        return WalletResponse.fromWallet(wallet);
    }
}
