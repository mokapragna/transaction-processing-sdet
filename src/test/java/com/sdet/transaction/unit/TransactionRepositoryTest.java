
package com.sdet.transaction.unit;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;
import com.sdet.transaction.model.TransactionType;
import com.sdet.transaction.repository.TransactionRepository;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class TransactionRepositoryTest {

    private TransactionRepository repository;

    // Initialize repository before every test
    @BeforeMethod
    public void setUp() {
        repository = new TransactionRepository();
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

    // TC01: Save valid transaction
    @Test
    public void testSaveTransaction() {

        Transaction transaction = createTransaction("TXN10001");

        repository.save(transaction);

        Assert.assertTrue(repository.existsById("TXN10001"));
    }

    // TC02: Retrieve existing transaction
    @Test
    public void testFindTransactionById() {

        Transaction transaction = createTransaction("TXN10002");

        repository.save(transaction);

        Optional<Transaction> result =
                repository.findById("TXN10002");

        Assert.assertTrue(result.isPresent());

        Assert.assertEquals(
                result.get().getTransactionId(),
                "TXN10002"
        );
    }

    // TC03: Retrieve nonexistent transaction
    @Test
    public void testFindNonExistingTransaction() {

        Optional<Transaction> result =
                repository.findById("TXN99999");

        Assert.assertFalse(result.isPresent());
    }

    // TC04: Check existing transaction
    @Test
    public void testExistsById() {

        repository.save(createTransaction("TXN10003"));

        Assert.assertTrue(
                repository.existsById("TXN10003")
        );
    }

    // TC05: Check nonexistent transaction
    @Test
    public void testDoesNotExistById() {

        Assert.assertFalse(
                repository.existsById("TXN99999")
        );
    }

    // TC06: Retrieve all transactions
    @Test
    public void testFindAllTransactions() {

        repository.save(createTransaction("TXN10004"));
        repository.save(createTransaction("TXN10005"));
        repository.save(createTransaction("TXN10006"));

        List<Transaction> transactions = repository.findAll();

        Assert.assertEquals(transactions.size(), 3);
    }

    // TC07: Reject duplicate transaction ID
    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testDuplicateTransactionId() {

        repository.save(createTransaction("TXN10007"));

        repository.save(createTransaction("TXN10007"));
    }

    // TC08: Reject null transaction
    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testSaveNullTransaction() {

        repository.save(null);
    }

    // TC09: Reject empty transaction ID
    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testSaveTransactionWithEmptyId() {

        repository.save(createTransaction(""));
    }

    // TC10: Delete existing transaction
    @Test
    public void testDeleteTransaction() {

        repository.save(createTransaction("TXN10008"));

        boolean deleted = repository.deleteById("TXN10008");

        Assert.assertTrue(deleted);

        Assert.assertFalse(
                repository.existsById("TXN10008")
        );
    }

    // TC11: Delete nonexistent transaction
    @Test
    public void testDeleteNonExistingTransaction() {

        boolean deleted = repository.deleteById("TXN99999");

        Assert.assertFalse(deleted);
    }

    // TC12: Count transactions
    @Test
    public void testTransactionCount() {

        repository.save(createTransaction("TXN10009"));
        repository.save(createTransaction("TXN10010"));

        Assert.assertEquals(repository.count(), 2);
    }

    // TC13: Delete all transactions
    @Test
    public void testDeleteAllTransactions() {

        repository.save(createTransaction("TXN10011"));
        repository.save(createTransaction("TXN10012"));

        repository.deleteAll();

        Assert.assertEquals(repository.count(), 0);
    }

    // TC14: Find transaction with empty ID
    @Test
    public void testFindTransactionWithEmptyId() {

        Optional<Transaction> result =
                repository.findById("");

        Assert.assertFalse(result.isPresent());
    }

    // TC15: Verify returned transaction list is unmodifiable
    @Test(expectedExceptions = UnsupportedOperationException.class)
    public void testFindAllReturnsUnmodifiableList() {

        repository.save(createTransaction("TXN10013"));

        repository.findAll().clear();
    }
}
