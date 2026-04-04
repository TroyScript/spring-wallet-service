# Spring Wallet Service
A simple SpringBoot microsservice that manages a virtual currency wallet with exchange rate and automated financial logic.

## Why I built this
The main objective of this project was learning unit tests.
This project serves as a sandbox to practice:
- Unit Tests: Implementing comprehensive Unit Tests with JUnit 5 and Mockito.
- Math Precision: Using BigDecimal to avoid floating-point errors on financial calculations.

## Features
- Balance Management: CRUD operations for user wallets.
- Currency Exchange: Conversion from UserCoin to Brazilian Real (BRL) using the CoinGecko API.
- Fee Calculation: A component that applies a 2% service fee to all transactions.

## Key concepts applied
- Unit Testing & Mocking.
- Declarative REST (Feign): Consume market data from CoinGecko.

## Technical Disclaimer
This is an educational/sandbox project, not ready for production.
