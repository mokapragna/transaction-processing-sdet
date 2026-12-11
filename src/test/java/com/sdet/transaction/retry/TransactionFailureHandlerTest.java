
package com.sdet.transaction.retry;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;
import com.sdet.transaction.model.TransactionType;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.testng.Assert.*;

public class TransactionFailureHandlerTest {

    private TransactionFailureHandler failureHandler;
    private Transaction transaction;

    @BeforeMethod
    public void setUp() {

        failureHandler = new TransactionFailureHandler();

        transaction = new Transaction();

        transaction.setTransactionId("TXN2001");
        transaction.setCustomerId("CUST001");
        transaction.setSourceAccount("ACC001");
        transaction.setDestinationAccount("ACC002");
        transaction.setAmount(new BigDecimal("5000"));
        transaction.setCurrency("INR");
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.PROCESSING);
        transaction.setCreatedAt(LocalDateTime.now());
    }

    @Test
    public void testRetryableExceptionClassification() {

        RetryableException exception =
                new RetryableException("Network timeout");

        assertTrue(failureHandler.isRetryable(exception));
    }

    @Test
    public void testPermanentExceptionClassification() {

        IllegalArgumentException exception =
                new IllegalArgumentException("Invalid account");

        assertFalse(failureHandler.isRetryable(exception));
    }

    @Test
    public void testMarkTransactionAsFailed() {

        failureHandler.markFailed(transaction);

        assertEquals(
                transaction.getStatus(),
                TransactionStatus.FAILED
        );
    }

    @Test
    public void testHandleFinalFailure() {

        RetryableException exception =
                new RetryableException("Maximum retries exhausted");

        failureHandler.handleFinalFailure(
                transaction,
                exception
        );

        assertEquals(
                transaction.getStatus(),
                TransactionStatus.FAILED
        );
    }

    @Test
    public void testNullTransactionIsRejected() {

        assertThrows(
                NullPointerException.class,
                () -> failureHandler.markFailed(null)
        );
    }

    @Test
    public void testNullExceptionIsRejected() {

        assertThrows(
                NullPointerException.class,
                () -> failureHandler.isRetryable(null)
        );
    }

    @Test
    public void testSuccessfulTransactionIsNotAutomaticallyChanged() {

        transaction.setStatus(TransactionStatus.SUCCESS);

        assertFalse(
                failureHandler.isRetryable(
                        new IllegalArgumentException("Business failure")
                )
        );

        assertEquals(
                transaction.getStatus(),
                TransactionStatus.SUCCESS
        );
    }
}
