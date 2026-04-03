package com.example.spring_wallet_service.exceptions;

public class NegativeDepositException extends RuntimeException {
    public NegativeDepositException() {
        super("Can't deposit negative values.");
    }
}