
package com.sdet.transaction.reporting;

import com.sdet.transaction.model.Transaction;
import com.sdet.transaction.model.TransactionStatus;
import com.sdet.transaction.model.TransactionType;
import com.sdet.transaction.repository.TransactionRepository;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.testng.Assert.*;

public class TransactionReportingServiceTest {

    private TransactionRepository repository;
    private TransactionReportingService reportingService;

    @BeforeMethod
    public void setUp() {

        repository = new TransactionRepository();

        reportingService =
                new TransactionReportingService(repository);
    }

    private Transaction createTransaction(
            String id,
            TransactionStatus status) {

        Transaction transaction = new Transaction();

        transaction.setTransactionId(id);
        transaction.setCustomerId("CUST001");
        transaction.setSourceAccount("ACC001");
        transaction.setDestinationAccount("ACC002");
        transaction.setAmount(new BigDecimal("1000"));
        transaction.setCurrency("INR");
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setStatus(status);
        transaction.setCreatedAt(LocalDateTime.now());

        return transaction;
    }

    @Test
    public void testGenerateReportWithMultipleStatuses() {

        repository.save(
                createTransaction("TXN001", TransactionStatus.SUCCESS)
        );

        repository.save(
                createTransaction("TXN002", TransactionStatus.SUCCESS)
        );

        repository.save(
                createTransaction("TXN003", TransactionStatus.FAILED)
        );

        repository.save(
                createTransaction("TXN004", TransactionStatus.PENDING)
        );

        repository.save(
                createTransaction("TXN005", TransactionStatus.PROCESSING)
        );

        TransactionReport report =
                reportingService.generateReport();

        assertEquals(report.getTotalTransactions(), 5L);
        assertEquals(report.getSuccessfulTransactions(), 2L);
        assertEquals(report.getFailedTransactions(), 1L);
        assertEquals(report.getPendingTransactions(), 1L);
        assertEquals(report.getProcessingTransactions(), 1L);
    }

    @Test
    public void testGenerateReportWhenRepositoryIsEmpty() {

        TransactionReport report =
                reportingService.generateReport();

        assertEquals(report.getTotalTransactions(), 0L);
        assertEquals(report.getSuccessfulTransactions(), 0L);
        assertEquals(report.getFailedTransactions(), 0L);
        assertEquals(report.getPendingTransactions(), 0L);
        assertEquals(report.getProcessingTransactions(), 0L);
    }

    @Test
    public void testReportWithOnlySuccessfulTransactions() {

        repository.save(
                createTransaction("TXN006", TransactionStatus.SUCCESS)
        );

        repository.save(
                createTransaction("TXN007", TransactionStatus.SUCCESS)
        );

        TransactionReport report =
                reportingService.generateReport();

        assertEquals(report.getTotalTransactions(), 2L);
        assertEquals(report.getSuccessfulTransactions(), 2L);
        assertEquals(report.getFailedTransactions(), 0L);
    }

    @Test
    public void testReportWithOnlyFailedTransactions() {

        repository.save(
                createTransaction("TXN008", TransactionStatus.FAILED)
        );

        repository.save(
                createTransaction("TXN009", TransactionStatus.FAILED)
        );

        TransactionReport report =
                reportingService.generateReport();

        assertEquals(report.getTotalTransactions(), 2L);
        assertEquals(report.getFailedTransactions(), 2L);
        assertEquals(report.getSuccessfulTransactions(), 0L);
    }

    @Test
    public void testReportTotalMatchesStatusCounts() {

        repository.save(
                createTransaction("TXN010", TransactionStatus.SUCCESS)
        );

        repository.save(
                createTransaction("TXN011", TransactionStatus.FAILED)
        );

        repository.save(
                createTransaction("TXN012", TransactionStatus.PENDING)
        );

        TransactionReport report =
                reportingService.generateReport();

        long calculatedTotal =
                report.getSuccessfulTransactions()
                + report.getFailedTransactions()
                + report.getPendingTransactions()
                + report.getProcessingTransactions();

        assertEquals(
                report.getTotalTransactions(),
                calculatedTotal
        );
    }
}
