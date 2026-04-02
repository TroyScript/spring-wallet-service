package com.example.spring_wallet_service.component;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FeeCalculator {
    private static final BigDecimal STANDARD_FEE = new BigDecimal("0.02");

    public static BigDecimal getStandardFee() {
        return STANDARD_FEE;
    }

    public BigDecimal calculateFee(BigDecimal amountToExchange) {
        return amountToExchange.multiply(STANDARD_FEE);
    }
}