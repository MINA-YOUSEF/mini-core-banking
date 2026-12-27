package com.minibank.exception;

import org.springframework.http.HttpStatus;

public class InactiveAccountException extends BankException {

    public InactiveAccountException(String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, message);
    }
}
