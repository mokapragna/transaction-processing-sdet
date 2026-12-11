
package com.sdet.transaction.retry;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;

import java.util.Objects;

public class TransactionFailureHandler {

    public boolean isRetryable(RuntimeException exception) {

        Objects.requireNonNull(
                exception,
                "Exception cannot be null"
        );

        return exception instanceof RetryableException;
    }

    public void markFailed(Transaction transaction) {

        Objects.requireNonNull(
                transaction,
                "Transaction cannot be null"
        );

        transaction.setStatus(TransactionStatus.FAILED);
    }

    public void handleFinalFailure(
            Transaction transaction,
            RuntimeException exception) {

        Objects.requireNonNull(
                exception,
                "Exception cannot be null"
        );

        // Call this only after retries are exhausted
        // or when the failure is permanent.
        markFailed(transaction);
    }
}
