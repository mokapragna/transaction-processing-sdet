
package com.sdet.transaction.unit;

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

import static org.testng.Assert.*;

public class TransactionProcessorTest {

    private TransactionProcessor processor;
    private TransactionRepository repository;

    @BeforeMethod
    public void setUp() {

        repository = new TransactionRepository();

        TransactionValidator validator = new TransactionValidator();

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
        transaction.setAmount(new BigDecimal("5000.00"));
        transaction.setCurrency("INR");
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setCreatedAt(LocalDateTime.now());

        return transaction;
    }

    @Test
    public void testSuccessfulTransactionProcessing() {

        Transaction transaction = createTransaction("TXN001");

        Transaction result = processor.process(transaction);

        assertNotNull(result);
        assertEquals(result.getTransactionId(), "TXN001");
        assertEquals(result.getStatus(), TransactionStatus.SUCCESS);
    }

    @Test
    public void testDuplicateTransaction() {

        Transaction transaction = createTransaction("TXN002");

        processor.process(transaction);

        assertThrows(
                IllegalStateException.class,
                () -> processor.process(
                        createTransaction("TXN002")
                )
        );
    }

    @Test
    public void testNullTransaction() {

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.process(null)
        );
    }

    @Test
    public void testRetrieveProcessedTransaction() {

        Transaction transaction = createTransaction("TXN003");

        processor.process(transaction);

        Transaction result =
                processor.getTransaction("TXN003");

        assertNotNull(result);
        assertEquals(result.getTransactionId(), "TXN003");
    }

    @Test
    public void testIsTransactionProcessed() {

        Transaction transaction = createTransaction("TXN004");

        processor.process(transaction);

        assertTrue(
                processor.isTransactionProcessed("TXN004")
        );
    }

    @Test
    public void testTransactionNotProcessed() {

        assertFalse(
                processor.isTransactionProcessed("UNKNOWN")
        );
    }

    @Test
    public void testTotalProcessedTransactions() {

        processor.process(createTransaction("TXN005"));
        processor.process(createTransaction("TXN006"));
        processor.process(createTransaction("TXN007"));

        assertEquals(
                processor.getTotalProcessedTransactions(),
                3L
        );
    }

    @Test
    public void testInvalidTransactionIsNotProcessed() {

        Transaction transaction = createTransaction("TXN008");

        transaction.setAmount(new BigDecimal("-100"));

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.process(transaction)
        );

        assertFalse(
                processor.isTransactionProcessed("TXN008")
        );
    }

    @Test
    public void testDifferentTransactionsCanBeProcessed() {

        Transaction first = createTransaction("TXN009");
        Transaction second = createTransaction("TXN010");

        Transaction firstResult = processor.process(first);
        Transaction secondResult = processor.process(second);

        assertEquals(
                firstResult.getStatus(),
                TransactionStatus.SUCCESS
        );

        assertEquals(
                secondResult.getStatus(),
                TransactionStatus.SUCCESS
        );

        assertEquals(
                processor.getTotalProcessedTransactions(),
                2L
        );
    }
}
