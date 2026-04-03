package com.example.spring_wallet_service.exceptions;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(Long id) {
        super(String.format("Wallet %s does not have enough balance.", id));
    }
}