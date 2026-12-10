# Requirement Traceability Matrix (RTM)

## 1. Document Information

| Item | Details |
|---|---|
| Project | Idempotent Background Transaction Processing Service |
| Assessment Level | FDE L2 |
| Role | SDET / Quality Engineering |
| Version | 1.0 |
| Status | Initial Draft |
| Automation Framework | Java + Maven + JUnit 5 |

## 2. RTM Objective

The purpose of this Requirement Traceability Matrix is to ensure that all functional and non-functional requirements are mapped to appropriate test scenarios and automation test cases.

This matrix provides traceability between:

- Assessment requirements.
- Test scenarios.
- Test case IDs.
- Expected results.
- Automation test classes.
- Test execution status.

## 3. Functional Requirement Traceability

| Requirement ID | Requirement | Test Case IDs | Expected Result | Automation Class |
|---|---|---|---|---|
| FR-01 | Accept transactions from a configurable or replaceable input source. | TC-ING-001, TC-ING-002 | Valid transactions are successfully accepted from the configured input source. | TransactionIngestionTest |
| FR-02 | Validate mandatory fields and reject malformed records. | TC-VAL-001 to TC-VAL-006 | Invalid records are rejected with appropriate validation errors. Valid records continue processing. | TransactionValidationTest |
| FR-03 | Maintain transaction processing state. | TC-ST-001, TC-ST-002 | Each transaction has a correctly maintained processing state. | TransactionStateTest |
| FR-04 | Support the required transaction status lifecycle. | TC-ST-003 to TC-ST-006 | Transactions move through valid statuses and do not enter invalid states. | TransactionLifecycleTest |
| FR-05 | Process each unique business transaction only once. | TC-IDEM-001 to TC-IDEM-004 | Repeated submissions do not create additional balance updates or ledger entries. | IdempotencyTest |
| FR-06 | Detect duplicate requests arriving later in the batch. | TC-DUP-001 to TC-DUP-003 | Later duplicate requests are detected and do not create duplicate business effects. | DuplicateTransactionTest |
| FR-07 | Define and implement an out-of-order handling strategy. | TC-ORD-001 to TC-ORD-005 | Transactions follow the documented ordering strategy and missing sequences are handled correctly. | TransactionOrderingTest |
| FR-08 | Simulate at least one retryable failure scenario. | TC-RET-001, TC-RET-002 | A configured transient failure is correctly simulated and identified. | TransactionRetryTest |
| FR-09 | Retry transient failures without creating duplicate effects. | TC-RET-003 to TC-RET-006 | Retried transactions produce only one business effect. Retry exhaustion is handled correctly. | RetryRecoveryTest |
| FR-10 | Separate business processing logic from input handling. | TC-ARC-001, TC-ARC-002 | Business processing can be tested independently of the input mechanism. | TransactionArchitectureTest |
| FR-11 | Produce a processing summary with counts by status. | TC-REP-001 to TC-REP-003 | Summary counts correctly represent processed, duplicate, failed, pending, and retried transactions. | ProcessingReportTest |
| FR-12 | Include tests for duplicate, out-of-order, invalid, and retry scenarios. | TC-COV-001 to TC-COV-004 | Automated tests cover all four mandatory scenario categories. | AssessmentCoverageTest |

## 4. Detailed Test Scenario Mapping

### 4.1 Transaction Ingestion — FR-01

| Test Case ID | Scenario | Expected Result | Priority |
|---|---|---|---|
| TC-ING-001 | Submit a valid transaction through the configured input source. | Transaction is accepted. | High |
| TC-ING-002 | Submit multiple transactions in one input batch. | All valid records are accepted for processing. | High |

### 4.2 Transaction Validation — FR-02

| Test Case ID | Scenario | Expected Result | Priority |
|---|---|---|---|
| TC-VAL-001 | Submit a transaction with missing transactionId. | Transaction is rejected. | High |
| TC-VAL-002 | Submit a transaction with missing accountId. | Transaction is rejected. | High |
| TC-VAL-003 | Submit a transaction with a negative amount. | Transaction is rejected. | High |
| TC-VAL-004 | Submit a transaction with an invalid transactionType. | Transaction is rejected. | High |
| TC-VAL-005 | Submit a transaction with missing currency. | Transaction is rejected. | Medium |
| TC-VAL-006 | Submit a batch containing invalid and valid transactions. | Invalid records are isolated; valid records continue processing. | Critical |

### 4.3 Transaction State and Lifecycle — FR-03, FR-04

| Test Case ID | Scenario | Expected Result | Priority |
|---|---|---|---|
| TC-ST-001 | Submit a new transaction. | Initial transaction state is recorded. | High |
| TC-ST-002 | Successfully process a valid transaction. | Transaction status becomes PROCESSED. | High |
| TC-ST-003 | Submit a duplicate transaction. | Duplicate is identified with DUPLICATE status or equivalent duplicate outcome. | High |
| TC-ST-004 | Simulate a transient processing failure. | Transaction moves to RETRY_PENDING. | High |
| TC-ST-005 | Exhaust the maximum retry attempts. | Transaction moves to FAILED. | High |
| TC-ST-006 | Attempt an invalid status transition. | Invalid transition is prevented or safely rejected. | Medium |

### 4.4 Idempotency — FR-05

| Test Case ID | Scenario | Expected Result | Priority |
|---|---|---|---|
| TC-IDEM-001 | Submit the same requestId multiple times. | Only one business effect is created. | Critical |
| TC-IDEM-002 | Submit the same transactionId with a different requestId and identical business payload. | Duplicate business transaction is detected. | Critical |
| TC-IDEM-003 | Submit the same transactionId with a different business payload. | Conflicting transaction is rejected or reported according to the documented policy. | Critical |
| TC-IDEM-004 | Replay a successfully processed transaction. | Existing result is returned or duplicate is identified; no additional business effect occurs. | Critical |

### 4.5 Duplicate Detection — FR-06

| Test Case ID | Scenario | Expected Result | Priority |
|---|---|---|---|
| TC-DUP-001 | Submit a transaction followed by its duplicate later in the same batch. | Later record is identified as duplicate. | Critical |
| TC-DUP-002 | Submit the same transaction multiple times in a batch. | Only one ledger entry and balance update occur. | Critical |
| TC-DUP-003 | Submit a duplicate after the original transaction has been processed. | Duplicate is detected without additional processing. | High |

### 4.6 Out-of-Order Processing — FR-07

| Test Case ID | Scenario | Expected Result | Priority |
|---|---|---|---|
| TC-ORD-001 | Submit sequence number 2 before sequence number 1. | Sequence 2 is handled according to the selected ordering policy. | Critical |
| TC-ORD-002 | Submit sequence number 3 before sequences 1 and 2. | Missing preceding sequences are handled correctly. | High |
| TC-ORD-003 | Submit the missing preceding sequence after a transaction becomes pending. | Pending transaction is reconsidered according to the ordering policy. | High |
| TC-ORD-004 | Submit a duplicate sequence event. | Duplicate event does not create an additional business effect. | High |
| TC-ORD-005 | Submit a stale or already-consumed sequence. | Stale event is handled according to the documented policy. | Medium |

### 4.7 Retry and Recovery — FR-08, FR-09

| Test Case ID | Scenario | Expected Result | Priority |
|---|---|---|---|
| TC-RET-001 | Configure a transaction to fail temporarily on its first attempt. | Transient failure is simulated and recorded. | Critical |
| TC-RET-002 | Verify the retry attempt counter after a transient failure. | Retry attempt count is incremented correctly. | High |
| TC-RET-003 | Retry a transaction after a failure before business effects are applied. | Transaction eventually succeeds without duplicate effects. | Critical |
| TC-RET-004 | Simulate failure after business effects are applied but before success acknowledgement. | Replay does not create another ledger entry or balance update. | Critical |
| TC-RET-005 | Exceed the maximum retry count. | Transaction is marked FAILED and remains traceable. | High |
| TC-RET-006 | Replay a failed or recoverable transaction. | Recovery follows the documented policy without duplicate effects. | High |

### 4.8 Architecture and Separation of Responsibilities — FR-10

| Test Case ID | Scenario | Expected Result | Priority |
|---|---|---|---|
| TC-ARC-001 | Test transaction business logic independently of input handling. | Business logic can be tested without depending on a specific input source. | Medium |
| TC-ARC-002 | Replace or configure the input source. | Processing logic remains independent of the input implementation. | Medium |

### 4.9 Processing Summary and Reporting — FR-11

| Test Case ID | Scenario | Expected Result | Priority |
|---|---|---|---|
| TC-REP-001 | Process a batch containing successful transactions. | Processed transaction count is correct. | High |
| TC-REP-002 | Process a batch containing duplicates and failed transactions. | Duplicate and failed counts are correct. | High |
| TC-REP-003 | Generate a summary after processing a mixed batch. | All reported status counts match the actual transaction states. | High |

### 4.10 Mandatory Assessment Coverage — FR-12

| Test Case ID | Required Coverage | Expected Result | Priority |
|---|---|---|---|
| TC-COV-001 | Duplicate transaction testing. | Duplicate processing is prevented. | Critical |
| TC-COV-002 | Out-of-order transaction testing. | Selected ordering strategy is validated. | Critical |
| TC-COV-003 | Invalid transaction testing. | Invalid records are rejected and isolated. | Critical |
| TC-COV-004 | Retry transaction testing. | Retry behavior is safe and does not create duplicate effects. | Critical |

## 5. Non-Functional Requirement Traceability

| NFR ID | Requirement Area | Test Case IDs | Expected Result |
|---|---|---|---|
| NFR-01 | Idempotency | TC-IDEM-001 to TC-IDEM-004 | No duplicate business effects. |
| NFR-02 | Ordering | TC-ORD-001 to TC-ORD-005 | Correct handling of out-of-order events. |
| NFR-03 | Resilience | TC-RET-001 to TC-RET-006 | Safe retries and recoverable failures. |
| NFR-04 | Data Consistency | TC-CON-001 to TC-CON-004 | Account balance, ledger, and transaction state remain consistent. |
| NFR-05 | Observability | TC-OBS-001 to TC-OBS-004 | Processing events and failures are traceable. |
| NFR-06 | Security and Data Handling | TC-SEC-001 to TC-SEC-003 | Sensitive data is not unnecessarily exposed and inputs are validated. |
| NFR-07 | Maintainability | TC-MNT-001 to TC-MNT-003 | Components are modular and business logic is independently testable. |

## 6. Additional Non-Functional Test Scenarios

### 6.1 Data Consistency

| Test Case ID | Scenario | Expected Result |
|---|---|---|
| TC-CON-001 | Compare account balance before and after a successful credit. | Balance increases by the transaction amount. |
| TC-CON-002 | Compare account balance before and after a successful debit. | Balance decreases by the transaction amount, subject to business validation rules. |
| TC-CON-003 | Verify ledger entries after duplicate submission. | Only one ledger entry exists for the unique business transaction. |
| TC-CON-004 | Simulate a failure during processing. | No partial or inconsistent business state remains. |

### 6.2 Observability

| Test Case ID | Scenario | Expected Result |
|---|---|---|
| TC-OBS-001 | Process a valid transaction. | Processing event is logged. |
| TC-OBS-002 | Process a duplicate transaction. | Duplicate event is identifiable in logs. |
| TC-OBS-003 | Trigger a retryable failure. | Failure and retry attempts are traceable. |
| TC-OBS-004 | Generate processing summary. | Summary provides accurate operational counts. |

### 6.3 Security and Data Handling

| Test Case ID | Scenario | Expected Result |
|---|---|---|
| TC-SEC-001 | Inspect logs for sensitive account information. | Sensitive information is masked or excluded. |
| TC-SEC-002 | Submit malformed transaction input. | Safe validation error is returned or recorded. |
| TC-SEC-003 | Inspect repository configuration. | No hardcoded secrets are present. |

### 6.4 Maintainability

| Test Case ID | Scenario | Expected Result |
|---|---|---|
| TC-MNT-001 | Review separation between input and business processing. | Responsibilities are clearly separated. |
| TC-MNT-002 | Run unit tests without an external input source. | Business logic can be tested independently. |
| TC-MNT-003 | Run the Maven test suite. | Tests execute through a repeatable build command. |

## 7. Test Priority Definitions

| Priority | Meaning |
|---|---|
| Critical | Failure can cause incorrect financial processing, duplicate effects, or data inconsistency. |
| High | Important business functionality or failure handling. |
| Medium | Supporting functionality, maintainability, or operational improvements. |
| Low | Nice-to-have coverage outside the mandatory assessment scope. |

## 8. Test Execution Status

All test cases are initially marked as NOT IMPLEMENTED.

Execution status will be updated after automation development and test execution.

| Status | Meaning |
|---|---|
| NOT IMPLEMENTED | Automation has not yet been developed. |
| IMPLEMENTED | Test automation has been written. |
| PASSED | Test executed successfully. |
| FAILED | Actual result differs from expected result. |
| BLOCKED | Test cannot execute due to an environment or dependency issue. |
| NOT APPLICABLE | Scenario is not applicable to the selected design. |

## 9. Traceability and Coverage Approach

- Every functional requirement must map to one or more test cases.
- Critical business scenarios must have automated coverage.
- Test case IDs will be used consistently across test documentation and automation classes.
- Test execution results will be updated after each execution cycle.
- Defects will be documented with their associated test case IDs.
- Regression testing will be performed after application changes.

## 10. Conclusion

This RTM establishes traceability between the assessment requirements and the SDET testing solution.

It will be used throughout the project to track requirement coverage, automation implementation, execution status, and quality risks.

The matrix will be updated as the application design and automation framework evolve.
