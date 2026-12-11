
package com.sdet.transaction.processor;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.service.TransactionService;

import java.util.Objects;

public class TransactionProcessor {

    private final TransactionService transactionService;

    public TransactionProcessor(TransactionService transactionService) {
        this.transactionService = Objects.requireNonNull(
                transactionService,
                "TransactionService cannot be null"
        );
    }

    public Transaction process(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException(
                    "Transaction cannot be null"
            );
        }

        // Check whether the transaction was already processed.
        if (transactionService.transactionExists(
                transaction.getTransactionId())) {

            throw new IllegalStateException(
                    "Duplicate transaction: "
                            + transaction.getTransactionId()
            );
        }

        // Delegate validation and processing to the service.
        return transactionService.processTransaction(transaction);
    }

    public Transaction getTransaction(String transactionId) {
        return transactionService.getTransaction(transactionId);
    }

    public boolean isTransactionProcessed(String transactionId) {
        return transactionService.transactionExists(transactionId);
    }

    public long getTotalProcessedTransactions() {
        return transactionService.getTotalTransactions();
    }
}
