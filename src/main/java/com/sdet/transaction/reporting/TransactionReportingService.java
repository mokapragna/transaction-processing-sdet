
package com.sdet.transaction.reporting;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;
import com.sdet.transaction.repository.TransactionRepository;

import java.util.List;
import java.util.Objects;

public class TransactionReportingService {

    private final TransactionRepository repository;

    public TransactionReportingService(
            TransactionRepository repository) {

        this.repository = Objects.requireNonNull(
                repository,
                "TransactionRepository cannot be null"
        );
    }

    public TransactionReport generateReport() {

        List<Transaction> transactions =
                repository.findAll();

        long successful = 0;
        long failed = 0;
        long pending = 0;
        long processing = 0;

        for (Transaction transaction : transactions) {

            if (transaction.getStatus() == TransactionStatus.SUCCESS) {
                successful++;

            } else if (transaction.getStatus() == TransactionStatus.FAILED) {
                failed++;

            } else if (transaction.getStatus() == TransactionStatus.PENDING) {
                pending++;

            } else if (transaction.getStatus() == TransactionStatus.PROCESSING) {
                processing++;
            }
        }

        return new TransactionReport(
                transactions.size(),
                successful,
                failed,
                pending,
                processing
        );
    }
}
