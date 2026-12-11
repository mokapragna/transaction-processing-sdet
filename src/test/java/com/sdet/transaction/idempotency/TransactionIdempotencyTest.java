
package com.sdet.transaction.idempotency;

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

public class TransactionIdempotencyTest {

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

    private Transaction createTransaction(
            String transactionId,
            String amount) {

        Transaction transaction = new Transaction();

        transaction.setTransactionId(transactionId);
        transaction.setCustomerId("CUST001");
        transaction.setSourceAccount("ACC001");
        transaction.setDestinationAccount("ACC002");
        transaction.setAmount(new BigDecimal(amount));
        transaction.setCurrency("INR");
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setCreatedAt(LocalDateTime.now());

        return transaction;
    }

    @Test
    public void testSameTransactionRequestIsNotProcessedTwice() {

        Transaction firstRequest =
                createTransaction("TXN1001", "5000");

        processor.process(firstRequest);

        Transaction retryRequest =
                createTransaction("TXN1001", "5000");

        assertThrows(
                IllegalStateException.class,
                () -> processor.process(retryRequest)
        );

        assertEquals(
                processor.getTotalProcessedTransactions(),
                1L
        );
    }

    @Test
    public void testSameTransactionIdWithDifferentAmountIsRejected() {

        Transaction firstRequest =
                createTransaction("TXN1002", "5000");

        processor.process(firstRequest);

        Transaction retryRequest =
                createTransaction("TXN1002", "10000");

        assertThrows(
                IllegalStateException.class,
                () -> processor.process(retryRequest)
        );

        assertEquals(
                processor.getTotalProcessedTransactions(),
                1L
        );

        Transaction storedTransaction =
                processor.getTransaction("TXN1002");

        assertEquals(
                storedTransaction.getAmount(),
                new BigDecimal("5000")
        );
    }

    @Test
    public void testDifferentTransactionIdsAreProcessed() {

        Transaction first =
                createTransaction("TXN1003", "2000");

        Transaction second =
                createTransaction("TXN1004", "3000");

        processor.process(first);
        processor.process(second);

        assertEquals(
                processor.getTotalProcessedTransactions(),
                2L
        );
    }

    @Test
    public void testDuplicateRequestDoesNotChangeOriginalStatus() {

        Transaction original =
                createTransaction("TXN1005", "7500");

        processor.process(original);

        assertEquals(
                original.getStatus(),
                TransactionStatus.SUCCESS
        );

        Transaction duplicate =
                createTransaction("TXN1005", "7500");

        assertThrows(
                IllegalStateException.class,
                () -> processor.process(duplicate)
        );

        Transaction stored =
                processor.getTransaction("TXN1005");

        assertEquals(
                stored.getStatus(),
                TransactionStatus.SUCCESS
        );
    }

    @Test
    public void testRepositoryDoesNotOverwriteExistingTransaction() {

        Transaction original =
                createTransaction("TXN1006", "4000");

        repository.save(original);

        Transaction duplicate =
                createTransaction("TXN1006", "9000");

        assertThrows(
                IllegalStateException.class,
                () -> repository.save(duplicate)
        );

        assertEquals(
                repository.findById("TXN1006").get().getAmount(),
                new BigDecimal("4000")
        );

        assertEquals(repository.count(), 1);
    }
}
