
package com.sdet.transaction.unit;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;
import com.sdet.transaction.model.TransactionType;
import com.sdet.transaction.validation.TransactionValidator;
import com.sdet.transaction.validation.ValidationResult;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;

public class TransactionValidatorTest {

    private TransactionValidator validator;

    // Initialize validator before every test
    @BeforeMethod
    public void setUp() {
        validator = new TransactionValidator();
    }

    // Helper method to create a valid transaction
    private Transaction createValidTransaction() {

        return new Transaction(
                "TXN10001",
                "CUST001",
                "ACC1001",
                "ACC2001",
                new BigDecimal("5000.00"),
                "INR",
                TransactionType.TRANSFER,
                TransactionStatus.PENDING
        );
    }

    // TC01: Verify valid transaction
    @Test
    public void testValidTransaction() {

        Transaction transaction = createValidTransaction();

        ValidationResult result = validator.validate(transaction);

        Assert.assertTrue(result.isValid());
        Assert.assertTrue(result.getErrors().isEmpty());
    }

    // TC02: Verify null transaction
    @Test
    public void testNullTransaction() {

        ValidationResult result = validator.validate(null);

        Assert.assertFalse(result.isValid());
        Assert.assertTrue(
                result.getErrors().contains("Transaction cannot be null")
        );
    }

    // TC03: Verify empty transaction ID
    @Test
    public void testEmptyTransactionId() {

        Transaction transaction = createValidTransaction();
        transaction.setTransactionId("");

        ValidationResult result = validator.validate(transaction);

        Assert.assertFalse(result.isValid());
        Assert.assertTrue(
                result.getErrors().contains("Transaction ID cannot be empty")
        );
    }

    // TC04: Verify empty customer ID
    @Test
    public void testEmptyCustomerId() {

        Transaction transaction = createValidTransaction();
        transaction.setCustomerId("");

        ValidationResult result = validator.validate(transaction);

        Assert.assertFalse(result.isValid());
        Assert.assertTrue(
                result.getErrors().contains("Customer ID cannot be empty")
        );
    }

    // TC05: Verify zero transaction amount
    @Test
    public void testZeroAmount() {

        Transaction transaction = createValidTransaction();
        transaction.setAmount(BigDecimal.ZERO);

        ValidationResult result = validator.validate(transaction);

        Assert.assertFalse(result.isValid());
        Assert.assertTrue(
                result.getErrors().contains("Amount must be greater than zero")
        );
    }

    // TC06: Verify negative transaction amount
    @Test
    public void testNegativeAmount() {

        Transaction transaction = createValidTransaction();
        transaction.setAmount(new BigDecimal("-100"));

        ValidationResult result = validator.validate(transaction);

        Assert.assertFalse(result.isValid());
        Assert.assertTrue(
                result.getErrors().contains("Amount must be greater than zero")
        );
    }

    // TC07: Verify unsupported currency
    @Test
    public void testUnsupportedCurrency() {

        Transaction transaction = createValidTransaction();
        transaction.setCurrency("XYZ");

        ValidationResult result = validator.validate(transaction);

        Assert.assertFalse(result.isValid());
        Assert.assertTrue(
                result.getErrors().contains("Unsupported currency: XYZ")
        );
    }

    // TC08: Verify same source and destination account
    @Test
    public void testSameSourceAndDestinationAccount() {

        Transaction transaction = createValidTransaction();
        transaction.setDestinationAccount("ACC1001");

        ValidationResult result = validator.validate(transaction);

        Assert.assertFalse(result.isValid());
        Assert.assertTrue(
                result.getErrors().contains(
                        "Source and destination accounts cannot be the same"
                )
        );
    }

    // TC09: Verify null transaction type
    @Test
    public void testNullTransactionType() {

        Transaction transaction = createValidTransaction();
        transaction.setTransactionType(null);

        ValidationResult result = validator.validate(transaction);

        Assert.assertFalse(result.isValid());
        Assert.assertTrue(
                result.getErrors().contains("Transaction type cannot be null")
        );
    }

    // TC10: Verify multiple validation errors
    @Test
    public void testMultipleValidationErrors() {

        Transaction transaction = createValidTransaction();

        transaction.setTransactionId("");
        transaction.setCustomerId("");
        transaction.setAmount(BigDecimal.ZERO);
        transaction.setCurrency("XYZ");

        ValidationResult result = validator.validate(transaction);

        Assert.assertFalse(result.isValid());

        Assert.assertTrue(result.getErrors().size() >= 4);
    }
}
