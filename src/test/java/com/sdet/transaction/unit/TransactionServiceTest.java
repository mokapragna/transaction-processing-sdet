
package com.sdet.transaction.unit;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;
import com.sdet.transaction.model.TransactionType;
import com.sdet.transaction.repository.TransactionRepository;
import com.sdet.transaction.service.TransactionService;
import com.sdet.transaction.validation.TransactionValidator;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;

public class TransactionServiceTest {

    private TransactionValidator validator;
    private TransactionRepository repository;
    private TransactionService service;

    // Initialize dependencies before every test
    @BeforeMethod
    public void setUp() {

        validator = new TransactionValidator();

        repository = new TransactionRepository();

        service = new TransactionService(
                validator,
                repository
        );
    }

    // Helper method to create a transaction
    private Transaction createTransaction(String transactionId) {

        return new Transaction(
                transactionId,
                "CUST001",
                "ACC1001",
                "ACC2001",
                new BigDecimal("5000.00"),
                "INR",
                TransactionType.TRANSFER,
                TransactionStatus.PENDING
        );
    }

    // TC01: Process valid transaction
    @Test
    public void testProcessValidTransaction() {

        Transaction transaction =
                createTransaction("TXN20001");

        Transaction result =
                service.processTransaction(transaction);

        Assert.assertNotNull(result);

        Assert.assertEquals(
                result.getStatus(),
                TransactionStatus.SUCCESS
        );
    }

    // TC02: Process invalid transaction
    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testProcessInvalidTransaction() {

        Transaction transaction =
                createTransaction("TXN20002");

        transaction.setAmount(BigDecimal.ZERO);

        service.processTransaction(transaction);
    }

    // TC03: Process duplicate transaction
    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testProcessDuplicateTransaction() {

        Transaction firstTransaction =
                createTransaction("TXN20003");

        Transaction secondTransaction =
                createTransaction("TXN20003");

        service.processTransaction(firstTransaction);

        service.processTransaction(secondTransaction);
    }

    // TC04: Retrieve existing transaction
    @Test
    public void testGetExistingTransaction() {

        Transaction transaction =
                createTransaction("TXN20004");

        service.processTransaction(transaction);

        Transaction result =
                service.getTransaction("TXN20004");

        Assert.assertNotNull(result);

        Assert.assertEquals(
                result.getTransactionId(),
                "TXN20004"
        );
    }

    // TC05: Retrieve nonexistent transaction
    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testGetNonExistingTransaction() {

        service.getTransaction("TXN99999");
    }

    // TC06: Check existing transaction
    @Test
    public void testTransactionExists() {

        Transaction transaction =
                createTransaction("TXN20005");

        service.processTransaction(transaction);

        Assert.assertTrue(
                service.transactionExists("TXN20005")
        );
    }

    // TC07: Check nonexistent transaction
    @Test
    public void testTransactionDoesNotExist() {

        Assert.assertFalse(
                service.transactionExists("TXN99999")
        );
    }

    // TC08: Verify transaction count
    @Test
    public void testGetTotalTransactions() {

        service.processTransaction(
                createTransaction("TXN20006")
        );

        service.processTransaction(
                createTransaction("TXN20007")
        );

        service.processTransaction(
                createTransaction("TXN20008")
        );

        Assert.assertEquals(
                service.getTotalTransactions(),
                3
        );
    }

    // TC09: Verify invalid transaction is not stored
    @Test
    public void testInvalidTransactionIsNotStored() {

        Transaction transaction =
                createTransaction("TXN20009");

        transaction.setAmount(new BigDecimal("-500"));

        try {

            service.processTransaction(transaction);

            Assert.fail("Expected validation exception");

        } catch (IllegalArgumentException exception) {

            Assert.assertFalse(
                    service.transactionExists("TXN20009")
            );
        }
    }

    // TC10: Verify successful transaction status
    @Test
    public void testSuccessfulTransactionStatus() {

        Transaction transaction =
                createTransaction("TXN20010");

        service.processTransaction(transaction);

        Transaction storedTransaction =
                service.getTransaction("TXN20010");

        Assert.assertEquals(
                storedTransaction.getStatus(),
                TransactionStatus.SUCCESS
        );
    }
}
