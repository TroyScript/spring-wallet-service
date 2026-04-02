package com.example.spring_wallet_service.service;

import com.example.spring_wallet_service.client.ExchangeClient;
import com.example.spring_wallet_service.component.FeeCalculator;
import com.example.spring_wallet_service.dto.ExchangeResponseDTO;
import com.example.spring_wallet_service.model.Wallet;
import com.example.spring_wallet_service.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final FeeCalculator feeCalculator;
    private final ExchangeClient exchangeClient;
    private final WalletRepository walletRepository;

    private Wallet getWalletById(Long id) {
        return walletRepository.findById(id).orElseThrow();
    }

    public BigDecimal getBalance(Long id) {
        var wallet = getWalletById(id);
        return wallet.getBalance();
    }

    public void deposit(Long id, BigDecimal amount) throws Exception {
        if (amount.signum() == -1) throw new Exception("Negative deposit");

        var wallet = getWalletById(id);
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);
    }

    public ExchangeResponseDTO exchangeToBrl(Long id, BigDecimal amountToExchange) throws Exception {
        if (amountToExchange.signum() == -1) throw new Exception("Negative amount to exchange");

        var wallet = getWalletById(id);
        var walletBalance = wallet.getBalance();
        if (walletBalance.compareTo(amountToExchange) <= 0) throw new Exception("Insufficient balance");

        var balanceAfterExchange = walletBalance.subtract(amountToExchange);

        var bitcoinPriceInBrl = exchangeClient.getBitcoinPrice();
        var grossBrlAmount = walletBalance.multiply(bitcoinPriceInBrl);
        var finalExchangedBrlAmount = feeCalculator.calculateFee(grossBrlAmount);

        wallet.setBalance(balanceAfterExchange);
        walletRepository.save(wallet);

        return new ExchangeResponseDTO(
                amountToExchange,
                bitcoinPriceInBrl,
                grossBrlAmount,
                FeeCalculator.getStandardFee(),
                finalExchangedBrlAmount
                );
    }
}