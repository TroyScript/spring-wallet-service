package com.example.spring_wallet_service.exceptions;

public class WalletNotFoundException extends RuntimeException {
    public WalletNotFoundException(Long id) {
        super(String.format("Wallet with id '%s' not found.", id));
    }
}