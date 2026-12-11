
package com.sdet.transaction.repository;

import com.sdet.transaction.model.Account;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class AccountRepository {

    private final ConcurrentMap<String, Account> accounts =
            new ConcurrentHashMap<>();

    // Save a new account
    public Account save(Account account) {

        if (account == null) {
            throw new IllegalArgumentException(
                    "Account cannot be null");
        }

        if (account.getAccountNumber() == null ||
                account.getAccountNumber().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Account number cannot be empty");
        }

        Account existing = accounts.putIfAbsent(
                account.getAccountNumber(), account);

        if (existing != null) {
            throw new IllegalStateException(
                    "Account already exists: "
                            + account.getAccountNumber());
        }

        return account;
    }

    // Find account using account number
    public Optional<Account> findByAccountNumber(
            String accountNumber) {

        if (accountNumber == null ||
                accountNumber.trim().isEmpty()) {
            return Optional.empty();
        }

        return Optional.ofNullable(accounts.get(accountNumber));
    }

    // Check whether account exists
    public boolean existsByAccountNumber(String accountNumber) {

        if (accountNumber == null ||
                accountNumber.trim().isEmpty()) {
            return false;
        }

        return accounts.containsKey(accountNumber);
    }

    // Retrieve all accounts
    public List<Account> findAll() {

        return Collections.unmodifiableList(
                new ArrayList<>(accounts.values()));
    }

    // Update an existing account
    public Account update(Account account) {

        if (account == null ||
                account.getAccountNumber() == null ||
                account.getAccountNumber().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Valid account details are required");
        }

        if (!accounts.containsKey(account.getAccountNumber())) {
            throw new IllegalStateException(
                    "Account does not exist: "
                            + account.getAccountNumber());
        }

        accounts.put(account.getAccountNumber(), account);

        return account;
    }

    // Delete an account
    public void deleteByAccountNumber(String accountNumber) {

        if (accountNumber == null ||
                accountNumber.trim().isEmpty()) {
            return;
        }

        accounts.remove(accountNumber);
    }

    // Get total account count
    public int count() {
        return accounts.size();
    }

    // Delete all accounts
    public void deleteAll() {
        accounts.clear();
    }
}
