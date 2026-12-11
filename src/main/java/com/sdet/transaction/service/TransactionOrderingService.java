
package com.sdet.transaction.service;

import com.sdet.transaction.model.Transaction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class TransactionOrderingService {

    public List<Transaction> sortByCreationTime(
            List<Transaction> transactions) {

        Objects.requireNonNull(
                transactions,
                "Transaction list cannot be null"
        );

        List<Transaction> sortedTransactions =
                new ArrayList<>(transactions);

        sortedTransactions.sort(
                Comparator.comparing(
                        Transaction::getCreatedAt,
                        Comparator.nullsLast(
                                Comparator.naturalOrder()
                        )
                )
        );

        return sortedTransactions;
    }

    public List<Transaction> sortByTransactionId(
            List<Transaction> transactions) {

        Objects.requireNonNull(
                transactions,
                "Transaction list cannot be null"
        );

        List<Transaction> sortedTransactions =
                new ArrayList<>(transactions);

        sortedTransactions.sort(
                Comparator.comparing(
                        Transaction::getTransactionId,
                        Comparator.nullsLast(
                                Comparator.naturalOrder()
                        )
                )
        );

        return sortedTransactions;
    }
}
