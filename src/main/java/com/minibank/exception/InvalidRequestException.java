package com.minibank.exception;

import org.springframework.http.HttpStatus;

public class InvalidRequestException extends BankException {

    public InvalidRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
