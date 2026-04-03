package com.example.spring_wallet_service.exceptions;

public class NegativeExchangeException extends RuntimeException {
    public NegativeExchangeException() {
        super("Can't exchange negative values.");
    }
}