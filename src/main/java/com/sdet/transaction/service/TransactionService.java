
package com.sdet.transaction.service;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;
import com.sdet.transaction.repository.TransactionRepository;
import com.sdet.transaction.validation.TransactionValidator;
import com.sdet.transaction.validation.ValidationResult;

public class TransactionService {

    private final TransactionValidator validator;
    private final TransactionRepository repository;

    // Constructor injection
    public TransactionService(
            TransactionValidator validator,
            TransactionRepository repository) {

        if (validator == null) {
            throw new IllegalArgumentException(
                    "TransactionValidator cannot be null"
            );
        }

        if (repository == null) {
            throw new IllegalArgumentException(
                    "TransactionRepository cannot be null"
            );
        }

        this.validator = validator;
        this.repository = repository;
    }

    // Process a transaction
    public Transaction processTransaction(Transaction transaction) {

        // Step 1: Validate transaction
        ValidationResult validationResult =
                validator.validate(transaction);

        if (!validationResult.isValid()) {

            throw new IllegalArgumentException(
                    "Transaction validation failed: "
                            + validationResult.getErrors()
            );
        }

        // Step 2: Check duplicate transaction ID
        String transactionId = transaction.getTransactionId();

        if (repository.existsById(transactionId)) {

            throw new IllegalArgumentException(
                    "Duplicate transaction ID: " + transactionId
            );
        }

        // Step 3: Update status to PROCESSING
        transaction.setStatus(TransactionStatus.PROCESSING);

        try {

            // Step 4: Save transaction
            repository.save(transaction);

            // Step 5: Update status to SUCCESS
            transaction.setStatus(TransactionStatus.SUCCESS);

            return transaction;

        } catch (RuntimeException exception) {

            // Mark transaction as FAILED
            transaction.setStatus(TransactionStatus.FAILED);

            throw exception;
        }
    }

    // Retrieve transaction by ID
    public Transaction getTransaction(String transactionId) {

        return repository.findById(transactionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Transaction not found: " + transactionId
                        )
                );
    }

    // Check transaction existence
    public boolean transactionExists(String transactionId) {

        return repository.existsById(transactionId);
    }

    // Get total transaction count
    public int getTotalTransactions() {

        return repository.count();
    }
}
