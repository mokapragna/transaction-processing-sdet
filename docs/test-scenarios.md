# Test Scenarios and Test Cases
## Idempotent Background Transaction Processing Service

## 1. Objective

This document defines the detailed test scenarios and test cases for validating the background transaction processing service.

The test cases are derived from the functional and non-functional requirements documented in the assessment.

The primary focus areas are:

- Transaction ingestion.
- Input validation.
- Transaction lifecycle.
- Idempotency.
- Duplicate detection.
- Out-of-order processing.
- Retry and recovery.
- Financial consistency.
- Processing reports.
- Error handling and observability.

## 2. Test Case Design Format

Each test case will contain:

- Test Case ID.
- Requirement ID.
- Test Scenario.
- Preconditions.
- Test Data.
- Execution Steps.
- Expected Result.
- Priority.
- Automation Status.

## 3. Transaction Ingestion Test Scenarios

### TC-ING-001: Verify valid transaction ingestion

**Requirement:** FR-01

**Priority:** P1

**Precondition:** Application is running and input source is configured.

**Test Data:**

```json
{
  "transactionId": "TXN-1001",
  "requestId": "REQ-1001",
  "accountId": "ACC-101",
  "transactionType": "CREDIT",
  "amount": 100,
  "currency": "INR",
  "sequenceNumber": 1
}
```

**Execution Steps:**

1. Prepare a valid transaction.
2. Submit the transaction through the configured input source.
3. Execute the processing workflow.
4. Verify that the transaction is received.

**Expected Result:**

- Transaction is successfully read.
- Transaction is converted into the expected model.
- Transaction is available for validation and processing.

### TC-ING-002: Verify multiple transaction ingestion

**Requirement:** FR-01

**Priority:** P1

**Execution Steps:**

1. Prepare a batch containing multiple valid transactions.
2. Submit the batch.
3. Execute the processing workflow.
4. Verify that every input record is considered.

**Expected Result:**

- All records are read.
- One invalid record does not prevent unrelated valid records from being processed.
- Processing results can be identified for each record.

## 4. Transaction Validation Test Scenarios

### TC-VAL-001: Verify mandatory field validation

**Requirement:** FR-02

**Priority:** P0

**Test Data:** Transaction with missing transactionId.

**Execution Steps:**

1. Prepare a transaction without transactionId.
2. Submit the record.
3. Execute validation.

**Expected Result:**

- Transaction is rejected.
- Meaningful validation error is returned.
- No ledger entry is created.
- No account balance is changed.

### TC-VAL-002: Verify invalid transaction type

**Requirement:** FR-02

**Priority:** P0

**Test Data:** Transaction type = TRANSFER.

**Expected Result:**

- Unsupported transaction type is rejected.
- No financial effect is applied.

### TC-VAL-003: Verify negative transaction amount

**Requirement:** FR-02

**Priority:** P0

**Test Data:** Debit amount = -10.

**Expected Result:**

- Invalid amount is rejected.
- Account balance remains unchanged.

### TC-VAL-004: Verify zero transaction amount

**Requirement:** FR-02

**Priority:** P1

**Test Data:** Amount = 0.

**Expected Result:**

- Transaction follows the documented amount validation rule.
- If zero amounts are not allowed, the transaction is rejected without financial effects.

### TC-VAL-005: Verify missing account ID

**Requirement:** FR-02

**Priority:** P0

**Expected Result:**

- Transaction is rejected.
- No account balance or ledger data is modified.

### TC-VAL-006: Verify invalid currency

**Requirement:** FR-02

**Priority:** P1

**Test Data:** Currency = INVALID.

**Expected Result:**

- Unsupported currency is rejected according to the configured currency validation rule.

## 5. Transaction Lifecycle Test Scenarios

### TC-ST-001: Verify initial transaction status

**Requirement:** FR-03, FR-04

**Priority:** P1

**Expected Result:**

- Newly accepted transaction is recorded with RECEIVED status.

### TC-ST-002: Verify successful transaction lifecycle

**Requirement:** FR-04

**Priority:** P1

**Expected Result:**

- Transaction moves through the applicable processing states.
- Successfully completed transaction has PROCESSED status.

### TC-ST-003: Verify duplicate transaction status

**Requirement:** FR-04

**Priority:** P0

**Expected Result:**

- Repeated transaction is identified as DUPLICATE.
- Original successful transaction remains unchanged.

### TC-ST-004: Verify retry pending status

**Requirement:** FR-04, FR-08

**Priority:** P0

**Expected Result:**

- Retryable failure is represented as RETRY_PENDING while awaiting another attempt.

### TC-ST-005: Verify failed transaction status

**Requirement:** FR-04

**Priority:** P0

**Expected Result:**

- Transaction that cannot be processed or has exhausted retry attempts is marked FAILED.

### TC-ST-006: Verify valid status transitions

**Requirement:** FR-03, FR-04

**Priority:** P1

**Expected Result:**

- Only permitted status transitions are allowed.
- Invalid transitions are rejected or prevented.

## 6. Idempotency Test Scenarios

### TC-IDEM-001: Verify repeated processing of the same transaction

**Requirement:** FR-05

**Priority:** P0

**Test Data:**

```text
Transaction ID: TXN-1001
Type: CREDIT
Amount: 100
```

**Execution Steps:**

1. Submit the transaction.
2. Process it successfully.
3. Submit the same transaction again.
4. Verify account balance.
5. Verify ledger entries.

**Expected Result:**

- First request is processed successfully.
- Second request is identified as duplicate.
- Account balance increases only once.
- Only one financial ledger entry exists.

### TC-IDEM-002: Verify idempotency across multiple batch records

**Requirement:** FR-05, FR-06

**Priority:** P0

**Execution Steps:**

1. Prepare a batch containing the same business transaction more than once.
2. Process the batch.
3. Verify processing results and ledger entries.

**Expected Result:**

- Only one financial effect is applied.
- Subsequent matching records are identified as duplicates.

### TC-IDEM-003: Verify retry does not create duplicate financial effects

**Requirement:** FR-09

**Priority:** P0

**Execution Steps:**

1. Submit a transaction.
2. Simulate a retryable failure.
3. Execute the retry.
4. Verify the transaction result.
5. Verify account balance and ledger.

**Expected Result:**

- Transaction is applied only once.
- Retry does not create duplicate ledger entries or balance changes.

### TC-IDEM-004: Verify same transaction ID with changed payload

**Requirement:** FR-05

**Priority:** P0

**Execution Steps:**

1. Submit and successfully process a transaction.
2. Submit another transaction using the same transaction ID but a different amount.
3. Verify duplicate/conflict handling.

**Expected Result:**

- Conflicting payload is not silently treated as a new valid financial transaction.
- The request is rejected or classified as a conflict according to the documented rule.
- No additional financial effect occurs.

## 7. Duplicate Detection Test Scenarios

### TC-DUP-001: Verify duplicate within the same batch

**Requirement:** FR-06

**Priority:** P0

**Expected Result:**

- Duplicate is detected even when it appears later in the same input batch.
- Only one financial effect is applied.

### TC-DUP-002: Verify duplicate in a subsequent batch

**Requirement:** FR-05, FR-06

**Priority:** P0

**Expected Result:**

- Previously processed transaction is identified when submitted in a later batch, while the repository state remains available.
- No duplicate financial effect is created.

### TC-DUP-003: Verify duplicate request with different request ID

**Requirement:** FR-05

**Priority:** P1

**Execution Steps:**

1. Submit a transaction with transaction ID TXN-1001 and request ID REQ-1.
2. Process successfully.
3. Resubmit the same business transaction using request ID REQ-2.

**Expected Result:**

- Duplicate business transaction is identified using the chosen business idempotency key.
- A new request ID does not cause a second financial effect.

## 8. Transaction Ordering Test Scenarios

### TC-ORD-001: Verify transactions received in correct sequence

**Requirement:** FR-07

**Priority:** P1

**Expected Result:**

- Transactions are processed in the defined sequence order.

### TC-ORD-002: Verify out-of-order transaction handling

**Requirement:** FR-07

**Priority:** P0

**Test Data:**

```text
Arrival order:
Sequence 2
Sequence 1
Sequence 3

Expected logical order:
Sequence 1
Sequence 2
Sequence 3
```

**Expected Result:**

- Sequence 2 is held pending until sequence 1 is available, under the selected sequence-gap policy.
- Processing follows the defined ordering strategy.

### TC-ORD-003: Verify missing sequence handling

**Requirement:** FR-07

**Priority:** P1

**Execution Steps:**

1. Submit sequence 1.
2. Submit sequence 3 without sequence 2.
3. Verify pending transaction information.

**Expected Result:**

- Sequence 3 is not incorrectly processed ahead of its required predecessor.
- Missing sequence information is identifiable.

### TC-ORD-004: Verify duplicate sequence number

**Requirement:** FR-07

**Priority:** P1

**Expected Result:**

- Duplicate sequence handling follows the documented conflict rule.
- No unintended financial effect occurs.

### TC-ORD-005: Verify transaction released after missing predecessor arrives

**Requirement:** FR-07

**Priority:** P1

**Execution Steps:**

1. Submit sequence 2.
2. Verify pending status.
3. Submit sequence 1.
4. Verify that the ordering mechanism releases eligible transactions.

**Expected Result:**

- Both transactions are handled in the required logical order.
- No transaction is lost or processed twice.

## 9. Retry and Recovery Test Scenarios

### TC-RET-001: Verify transient failure simulation

**Requirement:** FR-08

**Priority:** P0

**Expected Result:**

- Configured transient failure is triggered.
- Failure information is recorded.
- Transaction enters the appropriate retry state.

### TC-RET-002: Verify successful processing after retry

**Requirement:** FR-08, FR-09

**Priority:** P0

**Expected Result:**

- Transaction succeeds on a subsequent attempt.
- Final status is PROCESSED.
- Financial effect is applied once.

### TC-RET-003: Verify maximum retry attempt limit

**Requirement:** FR-08

**Priority:** P0

**Expected Result:**

- Retry attempts do not exceed the configured maximum.
- Transaction reaches FAILED after retry exhaustion.

### TC-RET-004: Verify retry attempt count

**Requirement:** FR-08

**Priority:** P1

**Expected Result:**

- Retry attempt count is accurately maintained.
- Processing report or transaction state exposes the relevant retry information.

### TC-RET-005: Verify failure before business effect

**Requirement:** FR-09

**Priority:** P0

**Expected Result:**

- Failed attempt does not create a partial financial effect.
- Subsequent retry can process the transaction safely.

### TC-RET-006: Verify failure after business effect but before acknowledgement

**Requirement:** FR-09

**Priority:** P0

**Expected Result:**

- A replay after the business effect does not apply the transaction again.
- Final ledger and balance reflect only one successful transaction.

## 10. Architecture and Separation of Concerns

### TC-ARC-001: Verify input source can be replaced

**Requirement:** FR-01, FR-10

**Priority:** P2

**Expected Result:**

- Business processing does not depend directly on JSON file handling.
- Input source can be replaced through the defined abstraction without rewriting business rules.

### TC-ARC-002: Verify business logic separation

**Requirement:** FR-10

**Priority:** P2

**Expected Result:**

- Validation, processing, idempotency, ordering, and persistence responsibilities are separated into appropriate components.

## 11. Reporting Test Scenarios

### TC-REP-001: Verify processing summary

**Requirement:** FR-11

**Priority:** P2

**Expected Result:**

- Summary includes accurate transaction counts by status.

### TC-REP-002: Verify duplicate count

**Requirement:** FR-11

**Priority:** P2

**Expected Result:**

- Duplicate transactions are included in the correct summary category.

### TC-REP-003: Verify failed and retry pending counts

**Requirement:** FR-11

**Priority:** P2

**Expected Result:**

- Failed and retry pending transactions are counted accurately.

## 12. Acceptance Coverage Scenarios

### TC-COV-001: Verify duplicate transaction acceptance criterion

**Priority:** P0

**Expected Result:**

- Duplicate requests do not result in duplicate balance updates or ledger entries.

### TC-COV-002: Verify out-of-order acceptance criterion

**Priority:** P0

**Expected Result:**

- Out-of-order transactions follow the documented strategy.

### TC-COV-003: Verify retry safety acceptance criterion

**Priority:** P0

**Expected Result:**

- Retry behavior does not violate idempotency.

### TC-COV-004: Verify invalid record isolation

**Priority:** P0

**Expected Result:**

- Invalid transactions are rejected without stopping unrelated valid records in the batch.

## 13. Data Consistency Test Scenarios

### TC-CON-001: Verify credit balance calculation

**Priority:** P0

**Test Data:** Initial balance 100, credit amount 50.

**Expected Result:** Final balance is 150.

### TC-CON-002: Verify debit balance calculation

**Priority:** P0

**Test Data:** Initial balance 100, debit amount 30.

**Expected Result:** Final balance is 70, subject to the configured overdraft policy.

### TC-CON-003: Verify no partial financial update

**Priority:** P0

**Expected Result:**

- Failed processing does not leave an inconsistent ledger and account balance.

### TC-CON-004: Verify reversal handling

**Priority:** P1

**Expected Result:**

- Reversal follows the defined business rules.
- A reversal cannot be applied repeatedly to create duplicate financial effects.

## 14. Observability Test Scenarios

### TC-OBS-001: Verify successful processing log

**Priority:** P2

**Expected Result:**

- Successful transaction processing is identifiable in logs.

### TC-OBS-002: Verify duplicate processing log

**Priority:** P2

**Expected Result:**

- Duplicate detection is identifiable in logs.

### TC-OBS-003: Verify failure details

**Priority:** P2

**Expected Result:**

- Failure reason and transaction reference are available for troubleshooting.

### TC-OBS-004: Verify processing summary accuracy

**Priority:** P2

**Expected Result:**

- Operational summary matches actual transaction processing outcomes.

## 15. Security and Data Handling Test Scenarios

### TC-SEC-001: Verify sensitive data is not unnecessarily logged

**Priority:** P1

**Expected Result:**

- Logs do not expose unnecessary sensitive customer information.

### TC-SEC-002: Verify safe error handling

**Priority:** P1

**Expected Result:**

- Error responses provide useful diagnostic information without exposing internal implementation details unnecessarily.

### TC-SEC-003: Verify secrets are not hardcoded

**Priority:** P1

**Expected Result:**

- No credentials or secrets are committed in source code or configuration files.

## 16. Maintainability Test Scenarios

### TC-MNT-001: Verify reusable test utilities

**Priority:** P2

**Expected Result:**

- Common test setup and assertions are reusable.

### TC-MNT-002: Verify test independence

**Priority:** P1

**Expected Result:**

- Test execution order does not affect individual test results.
- State is reset or isolated between tests.

### TC-MNT-003: Verify automated regression execution

**Priority:** P1

**Expected Result:**

- Automated test suite can execute using the Maven test command.

## 17. Test Case Priority Definitions

| Priority | Meaning |
|---|---|
| P0 | Critical business or financial correctness |
| P1 | Important functional and resilience behavior |
| P2 | Supporting, reporting, and maintainability behavior |

## 18. Automation Status

All test cases will initially be marked as NOT IMPLEMENTED.

Status values during implementation:

- NOT IMPLEMENTED.
- AUTOMATED.
- PASSED.
- FAILED.
- BLOCKED.
- NOT APPLICABLE.

A test case will only be marked PASSED after it has been executed successfully and supported by actual test evidence.

## 19. Test Execution Summary

The final execution summary will capture:

| Metric | Result |
|---|---|
| Total test cases | To be updated |
| Automated test cases | To be updated |
| Passed | To be updated |
| Failed | To be updated |
| Blocked | To be updated |
| Not implemented | To be updated |

Actual execution results will be recorded after the application and automation suite are implemented.

## 20. Conclusion

This test scenario document provides the detailed validation coverage for the idempotent transaction processing service.

The test cases prioritize financial correctness, duplicate prevention, ordering, retry safety, transaction lifecycle, and consistency.

These scenarios will guide the implementation of the automated test suite and provide traceability to the assessment requirements.
