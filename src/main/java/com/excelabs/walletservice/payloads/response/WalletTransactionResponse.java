package com.excelabs.walletservice.payloads.response;

import com.excelabs.walletservice.entity.Wallet;
import com.excelabs.walletservice.entity.WalletTransaction;
import com.excelabs.walletservice.enums.TransactionStatus;
import com.excelabs.walletservice.enums.TransactionType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
public class WalletTransactionResponse {
    private String reference;
    private TransactionType type;
    private BigDecimal amount;
    private String currency;
    private Wallet sourceWallet;
    private Wallet destinationWallet;
    private TransactionStatus status;
    private String externalReference;
    private String description;
    private WalletTransaction reversalOfTransaction;
    private Data createdAt;
    private OffsetDateTime updatedAt;
}
