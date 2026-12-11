
package com.sdet.transaction.concurrency;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;
import com.sdet.transaction.model.TransactionType;
import com.sdet.transaction.processor.TransactionProcessor;
import com.sdet.transaction.repository.TransactionRepository;
import com.sdet.transaction.service.TransactionService;
import com.sdet.transaction.validation.TransactionValidator;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.testng.Assert.*;

public class TransactionConcurrencyTest {

    private TransactionProcessor processor;
    private TransactionRepository repository;

    @BeforeMethod
    public void setUp() {

        repository = new TransactionRepository();

        TransactionValidator validator =
                new TransactionValidator();

        TransactionService service =
                new TransactionService(validator, repository);

        processor = new TransactionProcessor(service);
    }

    private Transaction createTransaction(String transactionId) {

        Transaction transaction = new Transaction();

        transaction.setTransactionId(transactionId);
        transaction.setCustomerId("CUST001");
        transaction.setSourceAccount("ACC001");
        transaction.setDestinationAccount("ACC002");
        transaction.setAmount(new BigDecimal("5000"));
        transaction.setCurrency("INR");
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setCreatedAt(LocalDateTime.now());

        return transaction;
    }

    @Test
    public void testConcurrentProcessingOfDifferentTransactions()
            throws Exception {

        int numberOfTransactions = 20;

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        CountDownLatch ready =
                new CountDownLatch(numberOfTransactions);

        CountDownLatch start =
                new CountDownLatch(1);

        List<Future<Transaction>> futures =
                new ArrayList<>();

        try {

            for (int i = 1; i <= numberOfTransactions; i++) {

                final String transactionId = "CONCURRENT" + i;

                Future<Transaction> future = executor.submit(() -> {

                    ready.countDown();
                    start.await();

                    return processor.process(
                            createTransaction(transactionId)
                    );
                });

                futures.add(future);
            }

            assertTrue(
                    ready.await(10, TimeUnit.SECONDS),
                    "Threads did not become ready in time"
            );

            start.countDown();

            for (Future<Transaction> future : futures) {

                Transaction result =
                        future.get(10, TimeUnit.SECONDS);

                assertEquals(
                        result.getStatus(),
                        TransactionStatus.SUCCESS
                );
            }

            assertEquals(
                    repository.count(),
                    numberOfTransactions
            );

        } finally {

            start.countDown();

            executor.shutdownNow();

            executor.awaitTermination(
                    5,
                    TimeUnit.SECONDS
            );
        }
    }

    @Test
    public void testConcurrentDuplicateTransactionRequests()
            throws Exception {

        int numberOfRequests = 20;

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        CountDownLatch ready =
                new CountDownLatch(numberOfRequests);

        CountDownLatch start =
                new CountDownLatch(1);

        AtomicInteger successfulRequests =
                new AtomicInteger(0);

        AtomicInteger duplicateRequests =
                new AtomicInteger(0);

        List<Future<?>> futures =
                new ArrayList<>();

        try {

            for (int i = 0; i < numberOfRequests; i++) {

                Future<?> future = executor.submit(() -> {

                    ready.countDown();
                    start.await();

                    try {

                        processor.process(
                                createTransaction("SAME-TXN-001")
                        );

                        successfulRequests.incrementAndGet();

                    } catch (IllegalStateException exception) {

                        duplicateRequests.incrementAndGet();
                    }

                    return null;
                });

                futures.add(future);
            }

            assertTrue(
                    ready.await(10, TimeUnit.SECONDS),
                    "Threads did not become ready in time"
            );

            start.countDown();

            for (Future<?> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }

            assertEquals(successfulRequests.get(), 1);

            assertEquals(
                    duplicateRequests.get(),
                    numberOfRequests - 1
            );

            assertEquals(repository.count(), 1);

        } finally {

            start.countDown();

            executor.shutdownNow();

            executor.awaitTermination(
                    5,
                    TimeUnit.SECONDS
            );
        }
    }

    @Test
    public void testConcurrentRepositorySavePreventsDuplicates()
            throws Exception {

        int numberOfRequests = 20;

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        CountDownLatch ready =
                new CountDownLatch(numberOfRequests);

        CountDownLatch start =
                new CountDownLatch(1);

        AtomicInteger successfulSaves =
                new AtomicInteger(0);

        AtomicInteger duplicateSaves =
                new AtomicInteger(0);

        List<Future<?>> futures =
                new ArrayList<>();

        try {

            for (int i = 0; i < numberOfRequests; i++) {

                Future<?> future = executor.submit(() -> {

                    ready.countDown();
                    start.await();

                    try {

                        repository.save(
                                createTransaction("REPO-TXN-001")
                        );

                        successfulSaves.incrementAndGet();

                    } catch (IllegalStateException exception) {

                        duplicateSaves.incrementAndGet();
                    }

                    return null;
                });

                futures.add(future);
            }

            assertTrue(
                    ready.await(10, TimeUnit.SECONDS),
                    "Threads did not become ready in time"
            );

            start.countDown();

            for (Future<?> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }

            assertEquals(successfulSaves.get(), 1);

            assertEquals(
                    duplicateSaves.get(),
                    numberOfRequests - 1
            );

            assertEquals(repository.count(), 1);

        } finally {

            start.countDown();

            executor.shutdownNow();

            executor.awaitTermination(
                    5,
                    TimeUnit.SECONDS
            );
        }
    }
}
