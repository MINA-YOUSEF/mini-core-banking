package com.minibank.exception;

import org.springframework.http.HttpStatus;

public class InsufficientFundsException extends BankException {

    public InsufficientFundsException(String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, message);
    }
}
