package com.excelabs.walletservice.payloads.request;

import lombok.Data;

import java.util.UUID;

@Data
public class CreateWalletRequest {
    UUID userId;
    String currency;
}
