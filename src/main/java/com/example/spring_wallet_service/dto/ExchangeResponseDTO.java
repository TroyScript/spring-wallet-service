package com.example.spring_wallet_service.dto;

import java.math.BigDecimal;

public record ExchangeResponseDTO(
        BigDecimal coinsExchanged,
        BigDecimal currentPrice,
        BigDecimal grossAmountBrl,
        BigDecimal feeApplied,
        BigDecimal netAmountBrl
) {}