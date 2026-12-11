
package com.sdet.transaction.repository;

import com.sdet.transaction.model.Transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class TransactionRepository {

    // In-memory storage for transactions
    private final Map<String, Transaction> transactions =
            new ConcurrentHashMap<>();

    // Save a new transaction
    public void save(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException(
                    "Transaction cannot be null"
            );
        }

        String transactionId = transaction.getTransactionId();

        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Transaction ID cannot be empty"
            );
        }

        Transaction existingTransaction =
                transactions.putIfAbsent(transactionId, transaction);

        if (existingTransaction != null) {
            throw new IllegalArgumentException(
                    "Transaction already exists: " + transactionId
            );
        }
    }

    // Retrieve transaction using transaction ID
    public Optional<Transaction> findById(String transactionId) {

        if (transactionId == null || transactionId.trim().isEmpty()) {
            return Optional.empty();
        }

        return Optional.ofNullable(
                transactions.get(transactionId)
        );
    }

    // Check whether transaction already exists
    public boolean existsById(String transactionId) {

        if (transactionId == null || transactionId.trim().isEmpty()) {
            return false;
        }

        return transactions.containsKey(transactionId);
    }

    // Retrieve all transactions
    public List<Transaction> findAll() {

        return Collections.unmodifiableList(
                new ArrayList<>(transactions.values())
        );
    }

    // Delete transaction using transaction ID
    public boolean deleteById(String transactionId) {

        if (transactionId == null || transactionId.trim().isEmpty()) {
            return false;
        }

        return transactions.remove(transactionId) != null;
    }

    // Get total number of transactions
    public int count() {

        return transactions.size();
    }

    // Remove all transactions
    public void deleteAll() {

        transactions.clear();
    }
}
