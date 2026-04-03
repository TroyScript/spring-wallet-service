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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {
    @Mock
    private WalletRepository walletRepository;

    @Mock
    private ExchangeClient exchangeClient;

    @Mock
    private FeeCalculator feeCalculator;

    @InjectMocks
    private WalletService walletService;

    private Wallet wallet;
    private static final Long WALLET_ID = 1L;
    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("0.01");

    @BeforeEach
    void setUp() {
        wallet = new Wallet();
        wallet.setId(WALLET_ID);
        wallet.setBalance(INITIAL_BALANCE);
    }

    @Nested
    @DisplayName("getBalance()")
    class GetBalance {
        @Test
        @DisplayName("Should return the wallet balance correctly")
        void shouldReturnWalletBalance() {
            when(walletRepository.findById(WALLET_ID))
                    .thenReturn(Optional.of(wallet));

            BigDecimal balance = walletService.getBalance(WALLET_ID);
            assertEquals(INITIAL_BALANCE, balance);

            verify(walletRepository, times(1)).findById(WALLET_ID);
        }

        @Test
        @DisplayName("Should throw WalletNotFoundException")
        void shouldThrowWalletNotFoundException() {
            when(walletRepository.findById(WALLET_ID))
                    .thenReturn(Optional.empty());

            assertThrows(
                    WalletNotFoundException.class,
                    () -> walletService.getBalance(WALLET_ID)
            );
        }

        @Nested
        @DisplayName("deposit()")
        class Deposit {
            @Test
            @DisplayName("Should deposit positive value and save wallet")
            void shouldDepositPositiveValue() {
                BigDecimal depositAmount = new BigDecimal("0.5");
                BigDecimal expectedAmount = INITIAL_BALANCE.add(depositAmount);

                when(walletRepository.findById(WALLET_ID))
                        .thenReturn(Optional.of(wallet));

                walletService.deposit(WALLET_ID, depositAmount);

                assertEquals(expectedAmount, wallet.getBalance());

                verify(walletRepository, times(1)).save(any(wallet.getClass()));
            }

            @Test
            @DisplayName("Should throw exception for negative deposit")
            void shouldThrowExceptionForNegativeDeposit() {
                BigDecimal depositAmount = new BigDecimal("-1");

                assertThrows(
                        NegativeDepositException.class,
                        () -> walletService.deposit(WALLET_ID, depositAmount)
                );

                verifyNoInteractions(walletRepository);
            }
        }

        @Nested
        @DisplayName("exchangeToBrl()")
        class exchangeToBrl {
            @Test
            @DisplayName("Should convert BTC to BRL and return ExchangeResponseDTO correctly.")
            void shouldExchangeAndReturnDTO() {
                BigDecimal amountToExchange = new BigDecimal("0.01");
                BigDecimal bitcoinPriceInBrl = new BigDecimal("300000");
                BigDecimal grossBrlAmount = INITIAL_BALANCE.multiply(bitcoinPriceInBrl);
                BigDecimal finalExchangedBrlAmount = feeCalculator.calculateFee(grossBrlAmount);

                when(walletRepository.findById(WALLET_ID)).thenReturn(Optional.of(wallet));
                when(exchangeClient.getBitcoinPrice()).thenReturn(bitcoinPriceInBrl);

                when(walletRepository.findById(WALLET_ID))
                        .thenReturn(Optional.of(wallet));

                ExchangeResponseDTO exchangeResponseDTO = walletService.exchangeToBrl(WALLET_ID, amountToExchange);

                assertNotNull(exchangeResponseDTO);
                assertEquals(exchangeResponseDTO.coinsExchanged(), amountToExchange);
                assertEquals(exchangeResponseDTO.currentPrice(), bitcoinPriceInBrl);
                assertEquals(exchangeResponseDTO.feeApplied(), FeeCalculator.getStandardFee());
                assertEquals(exchangeResponseDTO.grossAmountBrl(), grossBrlAmount);
                assertEquals(exchangeResponseDTO.netAmountBrl(), finalExchangedBrlAmount);

                verify(walletRepository, times(1)).save(any(wallet.getClass()));
            }

            @Test
            @DisplayName("Should throw NegativeExchangeException when negative amount is given.")
            void shouldThrowExceptionWhenNegativeAmount() {
                BigDecimal amountToExchange = new BigDecimal("-1");

                assertThrows(
                        NegativeExchangeException.class,
                        () -> walletService.exchangeToBrl(WALLET_ID, amountToExchange)
                );

                verifyNoInteractions(walletRepository);
                verifyNoInteractions(exchangeClient);
            }

            @Test
            @DisplayName("Should throw InsufficientBalanceException when balance is insufficient.")
            void shouldThrowExceptionWhenInsufficientBalance() {
                BigDecimal amountToExchange = new BigDecimal("100");

                when(walletRepository.findById(WALLET_ID)).thenReturn(Optional.of(wallet));

                assertThrows(
                        InsufficientBalanceException.class,
                        () -> walletService.exchangeToBrl(WALLET_ID, amountToExchange)
                );

                verifyNoInteractions(exchangeClient);
            }
        }
    }
}
