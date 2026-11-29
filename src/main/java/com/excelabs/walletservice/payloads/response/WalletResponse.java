package com.excelabs.walletservice.payloads.response;

import com.excelabs.walletservice.entity.Wallet;
import com.excelabs.walletservice.enums.WalletStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

@Data
@Builder
public class WalletResponse {
    private UUID userId;
    private BigDecimal balance;
    private BigDecimal reservedBalance;
    private String currency;
    private WalletStatus status;
    private Long version;
    private Date createdAt;
    private Date updatedAt;

    public static WalletResponse fromWallet(Wallet wallet){
        return WalletResponse.builder()
                .userId(wallet.getUserId())
                .build();
    }
}
