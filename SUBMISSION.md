# Yubi Engineering Campus Challenge

## Problem 4 – AI Voice Agent Safety & Invariant Verification

## 1. Problem Definition

AI voice agents interact with customers and may generate unsafe or misleading statements. The objective is to build a framework that continuously audits voice-agent transcripts and identifies potential safety violations.

## 2. Proposed Solution

I developed a Spring Boot-based transcript auditing system. It accepts conversation transcripts through REST APIs, checks them against configurable safety rules, and stores the audit results.

The current implementation detects:

- Unauthorized financial guarantees.
- Requests for sensitive information, including passwords, OTPs, CVVs and banking PINs.

## 3. Architecture

The application follows a layered architecture:

- Controller: Receives and validates API requests.
- DTO: Ensures required input fields are present.
- Service: Coordinates rule execution and database persistence.
- Rules: Independently checks transcripts.
- Repository: Stores and retrieves conversations and audit results.
- Entity: Represents persisted application data.

## 4. Invariants and Reliability

The implementation focuses on these invariants:

1. Every accepted audit request should produce a stored conversation and corresponding audit result.
2. A transcript matching a configured safety rule must be flagged.
3. A transcript with no detected violation must be marked SAFE.
4. Conversation and audit-result persistence should succeed or roll back together.
5. Multiple audit requests should be handled without losing successfully processed records.
6. Invalid requests should be rejected through input validation.

Transaction management is implemented using Spring's `@Transactional`. Automated tests cover persistence, rollback and concurrent requests.

## 5. Testing and Benchmarking

The project includes 17 automated tests, all passing.

- Safety rule tests: 13 passed.
- Service tests: 3 passed.
- Benchmark test: 1 passed.
- Failures: 0.
- Errors: 0.

The service tests cover persistence, transaction rollback and concurrent audit requests. The concurrency test evaluates 20 simultaneous audit requests.

A local in-memory benchmark evaluated 100,000 transcripts:

- Execution time: approximately 0.185 seconds.
- Throughput: approximately 540,730 transcripts per second.

This benchmark measures in-memory rule evaluation only. It does not measure complete API, database or production throughput.

## 6. Trade-offs and Scalability

The current implementation uses lightweight pattern matching. This is easy to understand, test and extend, but may miss violations expressed using unfamiliar wording or context.

The rules are independent, allowing additional checks to be introduced without changing the main service logic.

For larger workloads, the system could be extended with asynchronous processing, persistent production storage, monitoring and distributed deployment.

## 7. Limitations

The current implementation is a prototype and does not claim complete semantic safety detection or verified production capacity for 100,000 daily calls.

## 8. AI Assistance Audit Log

AI assistance was used for implementation guidance, debugging and test-case development.

One issue occurred when the controller expected request parameters while the API client sent JSON. The request failed because the expected parameters were missing.

I examined the Spring Boot console error, identified the request-binding mismatch and corrected the controller to use `@RequestBody` with a validated DTO. The API then accepted JSON requests successfully.

AI-generated suggestions were reviewed and tested before being incorporated into the project.