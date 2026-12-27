package com.minibank.exception;

import org.springframework.http.HttpStatus;

public class BusinessRuleException extends BankException {

    public BusinessRuleException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
