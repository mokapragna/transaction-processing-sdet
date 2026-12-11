
package com.sdet.transaction.validation;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class TransactionValidator {

    private static final Set<String> SUPPORTED_CURRENCIES =
            Set.of("INR", "USD", "EUR", "GBP");

    public ValidationResult validate(Transaction transaction) {

        List<String> errors = new ArrayList<>();

        // Check transaction object
        if (transaction == null) {
            errors.add("Transaction cannot be null");
            return new ValidationResult(false, errors);
        }

        // Validate Transaction ID
        if (isBlank(transaction.getTransactionId())) {
            errors.add("Transaction ID cannot be empty");
        }

        // Validate Customer ID
        if (isBlank(transaction.getCustomerId())) {
            errors.add("Customer ID cannot be empty");
        }

        // Validate Source Account
        if (isBlank(transaction.getSourceAccount())) {
            errors.add("Source account cannot be empty");
        }

        // Validate Destination Account
        if (isBlank(transaction.getDestinationAccount())) {
            errors.add("Destination account cannot be empty");
        }

        // Validate Amount
        BigDecimal amount = transaction.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Amount must be greater than zero");
        }

        // Validate Currency
        String currency = transaction.getCurrency();

        if (isBlank(currency)) {
            errors.add("Currency cannot be empty");
        } else if (!SUPPORTED_CURRENCIES.contains(currency.trim().toUpperCase())) {
            errors.add("Unsupported currency: " + currency);
        }

        // Validate Transaction Type
        if (transaction.getTransactionType() == null) {
            errors.add("Transaction type cannot be null");
        }

        // Validate Source and Destination Accounts
        if (transaction.getTransactionType() == TransactionType.TRANSFER
                && !isBlank(transaction.getSourceAccount())
                && !isBlank(transaction.getDestinationAccount())
                && transaction.getSourceAccount().trim()
                .equalsIgnoreCase(transaction.getDestinationAccount().trim())) {

            errors.add("Source and destination accounts cannot be the same");
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
