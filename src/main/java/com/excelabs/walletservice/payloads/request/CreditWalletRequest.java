package com.excelabs.walletservice.payloads.request;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreditWalletRequest {
    UUID walletId;
    BigDecimal amount;
    String reference;
    String description;
    String idempotencyKey;
}
