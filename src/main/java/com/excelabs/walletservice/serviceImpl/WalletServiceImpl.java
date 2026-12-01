package com.excelabs.walletservice.serviceImpl;

import com.excelabs.walletservice.entity.Wallet;
import com.excelabs.walletservice.entity.WalletLedger;
import com.excelabs.walletservice.entity.WalletTransaction;
import com.excelabs.walletservice.enums.EntryType;
import com.excelabs.walletservice.enums.TransactionStatus;
import com.excelabs.walletservice.enums.TransactionType;
import com.excelabs.walletservice.enums.WalletStatus;
import com.excelabs.walletservice.exception.DuplicateTransactionException;
import com.excelabs.walletservice.exception.WalletAlreadyExistsException;
import com.excelabs.walletservice.exception.WalletNotFoundException;
import com.excelabs.walletservice.exception.WalletTransactionNotFoundException;
import com.excelabs.walletservice.payloads.request.CreateWalletRequest;
import com.excelabs.walletservice.payloads.request.CreditWalletRequest;
import com.excelabs.walletservice.payloads.request.WalletTransferRequest;
import com.excelabs.walletservice.payloads.response.WalletResponse;
import com.excelabs.walletservice.payloads.response.WalletTransactionResponse;
import com.excelabs.walletservice.repository.WalletLedgerRepository;
import com.excelabs.walletservice.repository.WalletRepository;
import com.excelabs.walletservice.repository.WalletTransactionRepository;
import com.excelabs.walletservice.service.WalletService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.util.ObjectUtils;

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

    @Autowired
    WalletLedgerRepository walletLedgerRepository;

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
    @Transactional
    public WalletTransactionResponse creditWallet(CreditWalletRequest request) {
        /* Check for idempotencyKey
         * validate the request
         *
         *  */

        // 1. Validate amount
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Credit amount must be greater than zero");
        }

        // 2. Validate reference
        if (ObjectUtils.isEmpty(request.getReference())) {
            throw new IllegalArgumentException("Transaction reference is required");
        }

        // 3. Retrieve wallet with a database lock
        Wallet wallet = walletRepository.findByIdForUpdate(request.getWalletId())
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet not found: " + request.getWalletId()
                ));

        // 4. Validate wallet status
        if (wallet.getStatus() != WalletStatus.ACTIVE) {
            throw new IllegalStateException("Wallet is not active");
        }

        // 5. Prevent duplicate transactions
        if (walletTransactionRepository.existsByReference(request.getReference())) {
            throw new DuplicateTransactionException(
                    "Transaction reference already exists: " + request.getReference());
        }

        // 6. Update wallet balance
        BigDecimal newBalance = wallet.getBalance().add(request.getAmount());

        wallet.setBalance(newBalance);
        wallet.setUpdatedAt(OffsetDateTime.now());

        walletRepository.save(wallet);

        // 7. Create wallet transaction
        WalletTransaction transaction = new WalletTransaction();

        transaction.setReference(request.getReference());
        transaction.setDestinationWallet(wallet);
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(wallet.getCurrency());
        transaction.setType(TransactionType.FUNDING);
        transaction.setStatus(TransactionStatus.SUCCESSFUL);
        transaction.setDescription(request.getDescription());
        transaction.setCreatedAt(OffsetDateTime.now());

        WalletTransaction savedTransaction =
                walletTransactionRepository.save(transaction);

        // 8. Create ledger entry
        WalletLedger ledger = new WalletLedger();

        ledger.setWallet(wallet);
        ledger.setTransaction(savedTransaction);
        ledger.setEntryType(EntryType.CREDIT);
        ledger.setAmount(request.getAmount());
        ledger.setCurrency(wallet.getCurrency());
        ledger.setBalanceAfter(newBalance);
        ledger.setCreatedAt(OffsetDateTime.now());

        walletLedgerRepository.save(ledger);

        // 9. Return response
        return WalletTransactionResponse.fromEntity(savedTransaction);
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
