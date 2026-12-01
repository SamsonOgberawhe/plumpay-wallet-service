package com.excelabs.walletservice.payloads.response;

import com.excelabs.walletservice.entity.Wallet;
import com.excelabs.walletservice.entity.WalletTransaction;
import com.excelabs.walletservice.enums.TransactionStatus;
import com.excelabs.walletservice.enums.TransactionType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class WalletTransactionResponse {
    String reference;
    TransactionType type;
    BigDecimal amount;
    String currency;
    Wallet sourceWallet;
    Wallet destinationWallet;
    TransactionStatus status;
    String externalReference;
    String description;
    WalletTransaction reversalOfTransaction;
    Data createdAt;
    OffsetDateTime updatedAt;
    
    public static WalletTransactionResponse fromEntity(WalletTransaction walletTransaction){
        return WalletTransactionResponse.builder()
                
                .build();
    }
}
