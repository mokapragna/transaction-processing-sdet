
package com.sdet.transaction.retry;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.testng.Assert.*;

public class RetryExecutorTest {

    private RetryExecutor retryExecutor;

    @BeforeMethod
    public void setUp() {
        // Zero delay keeps unit tests fast.
        retryExecutor = new RetryExecutor(3, 0);
    }

    @Test
    public void testSuccessfulOperationWithoutRetry() {

        AtomicInteger attempts = new AtomicInteger(0);

        String result = retryExecutor.execute(() -> {
            attempts.incrementAndGet();
            return "SUCCESS";
        });

        assertEquals(result, "SUCCESS");
        assertEquals(attempts.get(), 1);
    }

    @Test
    public void testRetryAfterTemporaryFailure() {

        AtomicInteger attempts = new AtomicInteger(0);

        String result = retryExecutor.execute(() -> {

            int currentAttempt = attempts.incrementAndGet();

            if (currentAttempt < 3) {
                throw new RetryableException(
                        "Temporary service failure"
                );
            }

            return "SUCCESS";
        });

        assertEquals(result, "SUCCESS");
        assertEquals(attempts.get(), 3);
    }

    @Test
    public void testMaximumRetryAttemptsReached() {

        AtomicInteger attempts = new AtomicInteger(0);

        assertThrows(
                RetryableException.class,
                () -> retryExecutor.execute(() -> {

                    attempts.incrementAndGet();

                    throw new RetryableException(
                            "Service unavailable"
                    );
                })
        );

        assertEquals(attempts.get(), 3);
    }

    @Test
    public void testNonRetryableExceptionIsNotRetried() {

        AtomicInteger attempts = new AtomicInteger(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> retryExecutor.execute(() -> {

                    attempts.incrementAndGet();

                    throw new IllegalArgumentException(
                            "Invalid transaction"
                    );
                })
        );

        assertEquals(attempts.get(), 1);
    }

    @Test
    public void testNullOperationIsRejected() {

        assertThrows(
                NullPointerException.class,
                () -> retryExecutor.execute(null)
        );
    }

    @Test
    public void testInvalidMaximumAttempts() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new RetryExecutor(0, 100)
        );
    }

    @Test
    public void testNegativeDelayIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new RetryExecutor(3, -100)
        );
    }

    @Test
    public void testRetryConfiguration() {

        assertEquals(retryExecutor.getMaxAttempts(), 3);
        assertEquals(retryExecutor.getDelayMillis(), 0L);
    }
}
