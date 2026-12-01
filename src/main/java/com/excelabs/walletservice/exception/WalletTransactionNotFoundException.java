package com.excelabs.walletservice.exception;

import ch.qos.logback.core.util.StringUtil;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class WalletTransactionNotFoundException extends RuntimeException {

    public WalletTransactionNotFoundException(String message){
        super(message);
    }
}
