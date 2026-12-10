# FDE L2 Transaction Processing - SDET Solution

## Project Overview

This project demonstrates an SDET-focused solution for testing
an idempotent background transaction processing service.

The solution focuses on validating transaction processing under
duplicate, out-of-order, and retry-prone conditions.

## Business Scenarios

- Idempotent transaction processing
- Duplicate transaction detection
- Out-of-order transaction handling
- Retry and failure recovery
- Transaction status lifecycle
- Data consistency
- Processing summary and reporting

## Technology Stack

- Java 17
- Maven
- JUnit 5
- Jackson
- Rest Assured (if HTTP API testing is implemented)
- GitHub Actions

## Testing Scope

- Unit Testing
- Integration Testing
- API Testing
- Functional Testing
- Negative Testing
- Idempotency Testing
- Ordering Testing
- Retry and Recovery Testing
- Concurrency Testing

## Project Structure

- src/main/java - Application source code
- src/test/java - Automation test scripts
- src/test/resources - Test data
- docs - Requirements, test strategy and design documentation
- test-evidence - Execution evidence and reports

## Project Status

Step 1: Repository setup and project structure.
