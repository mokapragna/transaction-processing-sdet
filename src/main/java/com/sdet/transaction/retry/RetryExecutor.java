
package com.sdet.transaction.retry;

import java.util.Objects;
import java.util.function.Supplier;

public class RetryExecutor {

    private final int maxAttempts;
    private final long delayMillis;

    public RetryExecutor(int maxAttempts, long delayMillis) {

        if (maxAttempts < 1) {
            throw new IllegalArgumentException(
                    "Maximum attempts must be at least 1"
            );
        }

        if (delayMillis < 0) {
            throw new IllegalArgumentException(
                    "Delay cannot be negative"
            );
        }

        this.maxAttempts = maxAttempts;
        this.delayMillis = delayMillis;
    }

    public <T> T execute(Supplier<T> operation) {

        Objects.requireNonNull(
                operation,
                "Operation cannot be null"
        );

        int attempt = 0;

        while (attempt < maxAttempts) {

            attempt++;

            try {
                return operation.get();

            } catch (RetryableException exception) {

                if (attempt >= maxAttempts) {
                    throw exception;
                }

                waitBeforeRetry();
            }
        }

        throw new IllegalStateException(
                "Unexpected retry execution state"
        );
    }

    private void waitBeforeRetry() {

        if (delayMillis == 0) {
            return;
        }

        try {
            Thread.sleep(delayMillis);

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Retry interrupted",
                    exception
            );
        }
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public long getDelayMillis() {
        return delayMillis;
    }
}
