
package com.sdet.transaction.service;

import com.sdet.transaction.model.Account;
import com.sdet.transaction.repository.AccountRepository;

import java.math.BigDecimal;

public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {

        if (accountRepository == null) {
            throw new IllegalArgumentException(
                    "AccountRepository cannot be null");
        }

        this.accountRepository = accountRepository;
    }

    // Deposit money into an account
    public Account deposit(String accountNumber,
                           BigDecimal amount) {

        validateAmount(amount);

        synchronized (accountRepository) {

            Account account = getActiveAccount(accountNumber);

            BigDecimal updatedBalance =
                    account.getBalance().add(amount);

            account.setBalance(updatedBalance);

            return accountRepository.update(account);
        }
    }

    // Withdraw money from an account
    public Account withdraw(String accountNumber,
                            BigDecimal amount) {

        validateAmount(amount);

        synchronized (accountRepository) {

            Account account = getActiveAccount(accountNumber);

            if (account.getBalance().compareTo(amount) < 0) {
                throw new IllegalStateException(
                        "Insufficient account balance");
            }

            BigDecimal updatedBalance =
                    account.getBalance().subtract(amount);

            account.setBalance(updatedBalance);

            return accountRepository.update(account);
        }
    }

    // Retrieve account balance
    public BigDecimal getBalance(String accountNumber) {

        Account account = getActiveAccount(accountNumber);

        return account.getBalance();
    }

    // Retrieve account details
    public Account getAccount(String accountNumber) {

        return getActiveAccount(accountNumber);
    }

    // Validate account and account status
    private Account getActiveAccount(String accountNumber) {

        if (accountNumber == null ||
                accountNumber.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Account number cannot be empty");
        }

        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found: " + accountNumber));

        if (!account.isActive()) {
            throw new IllegalStateException(
                    "Account is inactive: " + accountNumber);
        }

        if (account.getBalance() == null ||
                account.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "Account has an invalid balance");
        }

        return account;
    }

    // Validate transaction amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null) {
            throw new IllegalArgumentException(
                    "Transaction amount cannot be null");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero");
        }
    }
}
