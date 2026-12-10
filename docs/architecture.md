# Architecture
## Idempotent Background Transaction Processing Service

## 1. Overview

This document describes the proposed architecture for the idempotent background transaction processing service.

The service is designed to process financial transaction requests that may arrive out of order, contain duplicates, or require retries after temporary failures.

The architecture emphasizes:

- Separation of business logic and input handling.
- Idempotent transaction processing.
- Duplicate detection.
- Defined transaction ordering.
- Retry-safe failure recovery.
- Consistent transaction and account state.
- Operational visibility through logs and processing reports.
- Maintainable and testable components.

The initial implementation will use Java 17, Maven, JUnit 5, Jackson, and lightweight in-memory persistence.

## 2. Architectural Style

A modular, layered architecture will be used.

The architecture separates the application into the following logical layers:

1. Input layer.
2. Processing and orchestration layer.
3. Business rules layer.
4. Persistence and state management layer.
5. Reporting and observability layer.

The objective is to keep transaction processing logic independent of the input mechanism and persistence implementation.

This makes it easier to replace the initial JSON input source with a REST API, message queue, scheduler, or database-backed job processor in a future implementation.

## 3. High-Level Architecture

```text
                  TRANSACTION INPUT
                 JSON / Sample Data
                         |
                         v
              +----------------------+
              |   Input Handler      |
              | Read and Deserialize |
              +----------------------+
                         |
                         v
              +----------------------+
              | Transaction Processor|
              | Workflow Orchestration|
              +----------------------+
                         |
                         v
              +----------------------+
              | Transaction Validator|
              | Mandatory Fields     |
              | Business Rules       |
              +----------------------+
                         |
                         v
              +----------------------+
              | Idempotency Service  |
              | Duplicate Detection  |
              | Payload Comparison  |
              +----------------------+
                         |
                         v
              +----------------------+
              | Ordering Service     |
              | Sequence Validation  |
              | Pending Transactions |
              +----------------------+
                         |
                         v
              +----------------------+
              | Retry Handler        |
              | Failure Simulation   |
              | Retry Attempts       |
              +----------------------+
                         |
                         v
              +----------------------+
              | Transaction Service  |
              | Apply Business Effect|
              +----------------------+
                         |
                         v
              +----------------------+
              | Repository / State   |
              | Transaction Records  |
              | Ledger Entries       |
              | Account Balances     |
              +----------------------+
                         |
                         v
              +----------------------+
              | Reporting Component  |
              | Status Counts        |
              | Processing Summary  |
              +----------------------+
```

The diagram represents the logical processing flow. The implementation may combine some responsibilities into reusable service classes while preserving separation of concerns.

## 4. Component Responsibilities

### 4.1 Input Handler

Responsibility:

- Read transaction requests from the configured input source.
- Deserialize JSON records into Java transaction objects.
- Pass records to the transaction processor.
- Keep input handling separate from business processing.

Initial implementation:

- Read sample transaction data from JSON files or a configured local source.

Future enhancement:

- Introduce a replaceable input adapter for REST APIs, message queues, or scheduled jobs.

### 4.2 Transaction Model

The transaction model represents the input transaction.

Minimum attributes:

| Field | Description |
|---|---|
| transactionId | Unique business transaction identifier |
| accountId | Account reference |
| transactionType | CREDIT, DEBIT, or REVERSAL |
| amount | Transaction amount |
| currency | Currency code |
| sequenceNumber | Sequence used for ordering |
| requestId | Request identifier |
| status | Current transaction processing status |

The model will use suitable Java types and validation rules to prevent invalid transaction data.

### 4.3 Transaction Validator

Responsibility:

- Validate mandatory transaction fields.
- Validate transaction type.
- Validate amount and currency.
- Validate sequence information.
- Reject malformed transaction requests.
- Return meaningful validation errors.

Example:

A debit transaction with a negative amount should be rejected before business processing.

Invalid records should not affect account balances or ledger entries.

### 4.4 Idempotency Service

Responsibility:

- Identify previously processed business transactions.
- Prevent duplicate financial effects.
- Compare transaction identity and payload where applicable.
- Handle duplicate and conflicting transaction requests.

Proposed initial design:

- Use transactionId as the business idempotency identifier.
- Maintain a processed transaction record in the repository.
- Maintain a payload fingerprint or equivalent comparison mechanism to identify conflicting reuse of a transaction ID.

Expected behavior:

- Same transaction ID and same business payload: classify as duplicate.
- Same transaction ID and different business payload: reject or mark as a conflict according to the documented business rule.
- New transaction ID: continue processing.

A retry of an already successfully applied transaction must not create another ledger entry or balance update.

### 4.5 Ordering Service

Responsibility:

- Evaluate transaction sequence numbers.
- Identify out-of-order requests.
- Maintain pending transactions where required.
- Allow processing when the required predecessor is available.
- Report unresolved sequence gaps.

Initial design decision:

Use a global sequence-number strategy for the supplied assessment sample.

This is an explicit simplifying assumption because the sample sequence numbers span multiple account IDs.

In a production system, ordering would normally be scoped according to the business requirement, such as per account or per transaction stream.

The ordering scope must be agreed with the upstream system before production implementation.

### 4.6 Retry Handler

Responsibility:

- Identify retryable processing failures.
- Track retry attempts.
- Simulate transient processing failures.
- Retry eligible transactions.
- Mark transactions as RETRY_PENDING or FAILED as appropriate.
- Ensure retry execution does not duplicate financial effects.

Initial implementation:

- Use a configurable failure simulation.
- Define a maximum retry attempt count.
- Retry transient failures according to the selected policy.

Future enhancement:

- Exponential backoff.
- Durable retry scheduling.
- Dead-letter queue.
- Operational replay and recovery.

### 4.7 Transaction Processing Service

Responsibility:

- Apply the business effect of a valid transaction.
- Handle CREDIT, DEBIT, and REVERSAL operations.
- Coordinate transaction, ledger, and account balance updates.
- Maintain valid transaction state transitions.
- Ensure business processing is not coupled to the input source.

For the lightweight implementation, updates to in-memory transaction state, ledger, and account balance will be coordinated within a controlled processing operation.

The design will make the intended transaction boundary explicit.

### 4.8 Repository / State Store

Responsibility:

Maintain the application's processing data.

The initial repository will maintain:

- Transaction records.
- Processed transaction identifiers.
- Payload fingerprints or equivalent duplicate comparison data.
- Ledger entries.
- Account balances.
- Retry information.
- Pending transaction information.

An in-memory implementation is sufficient for this assessment.

The repository will be designed behind an interface where practical so that persistent storage can be introduced later.

### 4.9 Reporting and Observability

Responsibility:

- Record important processing events.
- Identify successful transactions.
- Identify duplicate transactions.
- Identify failed transactions.
- Identify transactions awaiting retry.
- Generate processing summary counts.
- Provide enough information to troubleshoot failures.

The processing summary will include counts by transaction status.

Sensitive customer information should not be unnecessarily included in logs.

## 5. Transaction Processing Flow

The expected processing flow is:

1. Read transaction requests from the configured input source.
2. Convert input records into transaction objects.
3. Validate mandatory fields and business rules.
4. Mark valid transactions as RECEIVED.
5. Check whether the transaction has already been processed.
6. Identify duplicate or conflicting transaction requests.
7. Evaluate the transaction sequence.
8. Hold transactions that cannot yet be processed according to the ordering policy.
9. Mark eligible transactions as PROCESSING.
10. Apply the business transaction.
11. Update the transaction state, ledger, and account balance.
12. Mark successful transactions as PROCESSED.
13. On a retryable failure, mark the transaction as RETRY_PENDING and attempt recovery.
14. If retry attempts are exhausted, mark the transaction as FAILED.
15. Generate the final processing summary.

The exact ordering of validation, duplicate checks, and state updates will be implemented consistently and covered by automated tests.

## 6. Transaction Status Lifecycle

The service will use the following statuses:

| Status | Meaning |
|---|---|
| RECEIVED | Transaction has been accepted by the input handler |
| PROCESSING | Transaction is currently being processed |
| PROCESSED | Transaction has completed successfully |
| DUPLICATE | Transaction has already been processed or identified as a duplicate |
| FAILED | Transaction has failed and will not be retried automatically |
| RETRY_PENDING | Transaction is waiting for another processing attempt |

Additional internal states such as PENDING_ORDER may be introduced to represent transactions waiting for missing predecessors.

The implementation will define permitted state transitions and prevent invalid transitions.

## 7. Idempotency and Duplicate Handling Design

Idempotency is a critical business requirement.

The service must ensure that processing the same business transaction multiple times produces only one financial effect.

The initial design will use:

- A unique business transaction identifier.
- A repository lookup before applying financial effects.
- Payload comparison for conflicting transaction IDs.
- A controlled update of transaction state and ledger information.
- Automated tests for repeated requests and retries.

Example:

```text
First request:
TXN-1001 | CREDIT | 100
Result: PROCESSED

Second request:
TXN-1001 | CREDIT | 100
Result: DUPLICATE

Expected account balance impact: +100, not +200.
Expected ledger entries: one financial entry.
```

For production, idempotency must be protected against concurrent requests and application restarts using durable storage and database-level uniqueness constraints or equivalent guarantees.

## 8. Ordering Strategy

The initial implementation will use global sequence ordering for the supplied assessment sample.

Example:

```text
Arrival order:

Sequence 2 -> TXN-2002
Sequence 1 -> TXN-2001
Sequence 3 -> TXN-2003

Expected logical processing order:

Sequence 1 -> TXN-2001
Sequence 2 -> TXN-2002
Sequence 3 -> TXN-2003
```

A future sequence will be held pending until its required predecessor is available.

The service will make unresolved sequence gaps visible.

Important assumption:

The global sequence approach is intended only for the supplied sample and initial demonstration. A production implementation should establish whether sequence numbers are global, per account, or per transaction stream. Per-account ordering would require independent sequence tracking for each account.

## 9. Retry and Failure Handling Design

Transient failures may occur during background transaction processing.

The initial implementation will simulate a retryable failure.

Example:

```text
Attempt 1:
Transaction processing started.
Simulated transient failure.
Status: RETRY_PENDING

Attempt 2:
Transaction processing successful.
Status: PROCESSED
```

Retry rules:

- Only eligible transient failures should be retried.
- Retry attempts must be tracked.
- Maximum retry attempts must be configurable.
- A successfully applied transaction must not be applied again.
- Exhausted retries must result in a clear FAILED state.
- Failure details should be available for troubleshooting.

The implementation will test failures before business effects and retries after a successful effect where appropriate, to verify that replay does not create duplicate financial updates.

## 10. Data Consistency Design

The service must avoid partial updates to financial state.

For a successful transaction, the intended business operation includes:

1. Recording the transaction outcome.
2. Creating the corresponding ledger entry.
3. Updating the account balance.
4. Recording the idempotency outcome.

These updates must be coordinated so that a failed operation does not leave an inconsistent state.

For the initial in-memory implementation, this will be demonstrated through controlled processing logic and failure-path tests.

This does not provide the durability or cross-process atomicity of a production database transaction.

A production version would use database transactions, constraints, concurrency controls, and appropriate recovery mechanisms.

## 11. Observability and Reporting

The service will provide basic operational visibility through:

- Structured or consistently formatted logs.
- Transaction processing status.
- Retry attempt information.
- Failure reason.
- Duplicate detection information.
- Processing summary counts.

Example processing summary:

```text
Total Received: 6
Processed:      3
Duplicate:      1
Failed:         1
Retry Pending:  1
```

These are illustrative values, not actual execution results.

Actual counts will be generated from the implemented processing run.

## 12. Error Handling and Security

The service will:

- Validate input before business processing.
- Avoid logging unnecessary customer or sensitive data.
- Avoid hardcoded credentials or secrets.
- Provide safe and meaningful error messages.
- Isolate invalid records where practical.
- Preserve useful diagnostic information without exposing sensitive data.

## 13. Proposed Package Structure

```text
src/main/java/com/sdet/transaction/
│
├── model/
│   ├── Transaction.java
│   ├── TransactionStatus.java
│   └── TransactionType.java
│
├── application/
│   └── TransactionApplication.java
│
├── input/
│   ├── TransactionInputSource.java
│   └── JsonTransactionInputSource.java
│
├── processor/
│   └── TransactionProcessor.java
│
├── service/
│   ├── TransactionService.java
│   ├── IdempotencyService.java
│   └── OrderingService.java
│
├── validation/
│   └── TransactionValidator.java
│
├── retry/
│   └── RetryHandler.java
│
├── repository/
│   ├── TransactionRepository.java
│   └── InMemoryTransactionRepository.java
│
└── reporting/
    └── ProcessingReport.java
```

The final package structure may be adjusted during implementation, provided the separation of responsibilities is maintained.

## 14. Test Architecture

Automated tests will validate the behavior of individual components and complete processing workflows.

Planned test areas:

- Transaction validation tests.
- Transaction lifecycle tests.
- Idempotency tests.
- Duplicate transaction tests.
- Ordering tests.
- Retry and recovery tests.
- Ledger and balance consistency tests.
- Processing report tests.
- Integration tests for complete processing flows.

JUnit 5 will be used for automated test execution.

Jackson will support JSON test data handling.

Rest Assured will be introduced only if a REST API is implemented.

## 15. Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Application and test implementation |
| Maven | Build and dependency management |
| JUnit 5 | Unit and integration tests |
| Jackson | JSON serialization and deserialization |
| Git | Version control |
| GitHub | Repository and collaboration |
| GitHub Actions | Automated build and test execution |

No complex UI or external paid infrastructure is required.

## 16. Production Readiness and Future Enhancements

The initial solution is intentionally lightweight.

The following enhancements would be considered before production deployment:

- Durable database-backed transaction state.
- Unique database constraints for idempotency.
- Atomic ledger and balance updates.
- Concurrency-safe processing.
- Real queue or scheduler integration.
- Account-level or stream-level ordering.
- Configurable retry backoff.
- Dead-letter queue and manual replay.
- Monitoring and distributed tracing.
- Operational dashboards and alerting.
- Recovery procedures after application restart.
- Secure configuration and secret management.

## 17. Architecture Decisions and Trade-offs

| Decision | Reason | Trade-off |
|---|---|---|
| Java 17 | Familiar, maintainable implementation | Requires JVM |
| Maven | Standard dependency and build management | Requires dependency configuration |
| JUnit 5 | Simple automated testing | Separate API framework needed if API is added |
| In-memory repository | Lightweight assessment implementation | Data is not durable across restarts |
| JSON input | Easy to configure and replace | Does not provide real queue semantics |
| Global sequence for sample | Fits supplied sample data | Not a general production ordering model |
| Simulated retry | Demonstrates recovery behavior without external infrastructure | Does not reproduce all real network or broker failures |

## 18. Conclusion

The proposed architecture provides a modular foundation for a reliable background transaction processing service.

It addresses the main assessment requirements through clear component responsibilities, idempotent processing, duplicate detection, ordering, retry handling, transaction state management, consistency checks, and operational reporting.

The implementation will prioritize working core behavior, meaningful automated tests, transparent design decisions, and clear production-readiness considerations.
