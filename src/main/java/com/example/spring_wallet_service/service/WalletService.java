package com.example.spring_wallet_service.service;

import com.example.spring_wallet_service.client.ExchangeClient;
import com.example.spring_wallet_service.component.FeeCalculator;
import com.example.spring_wallet_service.dto.ExchangeResponseDTO;
import com.example.spring_wallet_service.exceptions.InsufficientBalanceException;
import com.example.spring_wallet_service.exceptions.NegativeDepositException;
import com.example.spring_wallet_service.exceptions.NegativeExchangeException;
import com.example.spring_wallet_service.exceptions.WalletNotFoundException;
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
        return walletRepository.findById(id)
                .orElseThrow(() -> new WalletNotFoundException(id));
    }

    public BigDecimal getBalance(Long id) {
        var wallet = getWalletById(id);
        return wallet.getBalance();
    }

    public void deposit(Long id, BigDecimal amount) {
        if (amount.signum() == -1) throw new NegativeDepositException();

        var wallet = getWalletById(id);
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);
    }

    public ExchangeResponseDTO exchangeToBrl(Long id, BigDecimal amountToExchange) {
        if (amountToExchange.signum() == -1) throw new NegativeExchangeException();

        var wallet = getWalletById(id);
        var walletBalance = wallet.getBalance();
        if (walletBalance.compareTo(amountToExchange) <= 0) throw new InsufficientBalanceException(id);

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