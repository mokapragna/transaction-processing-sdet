
package com.sdet.transaction.ordering;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;
import com.sdet.transaction.model.TransactionType;
import com.sdet.transaction.service.TransactionOrderingService;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.testng.Assert.*;

public class TransactionOrderingTest {

    private TransactionOrderingService orderingService;

    @BeforeMethod
    public void setUp() {
        orderingService = new TransactionOrderingService();
    }

    private Transaction createTransaction(
            String transactionId,
            LocalDateTime createdAt) {

        Transaction transaction = new Transaction();

        transaction.setTransactionId(transactionId);
        transaction.setCustomerId("CUST001");
        transaction.setSourceAccount("ACC001");
        transaction.setDestinationAccount("ACC002");
        transaction.setAmount(new BigDecimal("1000"));
        transaction.setCurrency("INR");
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setCreatedAt(createdAt);

        return transaction;
    }

    @Test
    public void testTransactionsAreSortedByCreationTime() {

        Transaction first = createTransaction(
                "TXN003",
                LocalDateTime.of(2026, 12, 11, 10, 0)
        );

        Transaction second = createTransaction(
                "TXN001",
                LocalDateTime.of(2026, 12, 11, 8, 0)
        );

        Transaction third = createTransaction(
                "TXN002",
                LocalDateTime.of(2026, 12, 11, 9, 0)
        );

        List<Transaction> transactions =
                Arrays.asList(first, second, third);

        List<Transaction> result =
                orderingService.sortByCreationTime(transactions);

        assertEquals(
                result.get(0).getTransactionId(),
                "TXN001"
        );

        assertEquals(
                result.get(1).getTransactionId(),
                "TXN002"
        );

        assertEquals(
                result.get(2).getTransactionId(),
                "TXN003"
        );
    }

    @Test
    public void testOriginalListIsNotModified() {

        Transaction first = createTransaction(
                "TXN002",
                LocalDateTime.of(2026, 12, 11, 10, 0)
        );

        Transaction second = createTransaction(
                "TXN001",
                LocalDateTime.of(2026, 12, 11, 8, 0)
        );

        List<Transaction> original =
                new ArrayList<>(Arrays.asList(first, second));

        List<Transaction> result =
                orderingService.sortByCreationTime(original);

        assertEquals(
                original.get(0).getTransactionId(),
                "TXN002"
        );

        assertEquals(
                result.get(0).getTransactionId(),
                "TXN001"
        );
    }

    @Test
    public void testTransactionsSortedByTransactionId() {

        List<Transaction> transactions = Arrays.asList(
                createTransaction(
                        "TXN003",
                        LocalDateTime.now()
                ),
                createTransaction(
                        "TXN001",
                        LocalDateTime.now()
                ),
                createTransaction(
                        "TXN002",
                        LocalDateTime.now()
                )
        );

        List<Transaction> result =
                orderingService.sortByTransactionId(transactions);

        assertEquals(
                result.get(0).getTransactionId(),
                "TXN001"
        );

        assertEquals(
                result.get(1).getTransactionId(),
                "TXN002"
        );

        assertEquals(
                result.get(2).getTransactionId(),
                "TXN003"
        );
    }

    @Test
    public void testEmptyTransactionList() {

        List<Transaction> result =
                orderingService.sortByCreationTime(
                        new ArrayList<>()
                );

        assertTrue(result.isEmpty());
    }

    @Test
    public void testNullTransactionList() {

        assertThrows(
                NullPointerException.class,
                () -> orderingService.sortByCreationTime(null)
        );
    }

    @Test
    public void testNullTimestampIsPlacedLast() {

        Transaction first = createTransaction(
                "TXN001",
                LocalDateTime.of(2026, 12, 11, 8, 0)
        );

        Transaction second = createTransaction(
                "TXN002",
                null
        );

        List<Transaction> transactions =
                Arrays.asList(second, first);

        List<Transaction> result =
                orderingService.sortByCreationTime(transactions);

        assertEquals(
                result.get(0).getTransactionId(),
                "TXN001"
        );

        assertEquals(
                result.get(1).getTransactionId(),
                "TXN002"
        );
    }
}
