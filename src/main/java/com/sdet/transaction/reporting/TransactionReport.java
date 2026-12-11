
package com.sdet.transaction.reporting;

public class TransactionReport {

    private final long totalTransactions;
    private final long successfulTransactions;
    private final long failedTransactions;
    private final long pendingTransactions;
    private final long processingTransactions;

    public TransactionReport(
            long totalTransactions,
            long successfulTransactions,
            long failedTransactions,
            long pendingTransactions,
            long processingTransactions) {

        this.totalTransactions = totalTransactions;
        this.successfulTransactions = successfulTransactions;
        this.failedTransactions = failedTransactions;
        this.pendingTransactions = pendingTransactions;
        this.processingTransactions = processingTransactions;
    }

    public long getTotalTransactions() {
        return totalTransactions;
    }

    public long getSuccessfulTransactions() {
        return successfulTransactions;
    }

    public long getFailedTransactions() {
        return failedTransactions;
    }

    public long getPendingTransactions() {
        return pendingTransactions;
    }

    public long getProcessingTransactions() {
        return processingTransactions;
    }

    @Override
    public String toString() {

        return "Transaction Report {" +
                "total=" + totalTransactions +
                ", successful=" + successfulTransactions +
                ", failed=" + failedTransactions +
                ", pending=" + pendingTransactions +
                ", processing=" + processingTransactions +
                '}';
    }
}
