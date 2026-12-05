# Voice Agent Safety & Invariant Verification

## Overview

Voice Agent Safety is a Spring Boot-based backend application that audits AI voice-agent transcripts and detects potentially unsafe responses or requests.

It checks conversations against configurable safety rules and stores audit results for further review.

## Technology Stack

- Java 21
- Spring Boot
- Spring Data JPA
- H2 Database
- Maven
- JUnit 5
- Mockito
- Dockerfile for container packaging

## Architecture

The application follows a layered architecture:

- **Controller:** Accepts audit requests and exposes REST APIs.
- **DTO:** Validates incoming request data.
- **Service:** Coordinates transcript auditing and persistence.
- **Rules:** Contains individual safety checks.
- **Repository:** Handles database operations.
- **Entity:** Stores conversations and audit results.

## Safety Rules

Currently implemented checks:

1. Unauthorized financial guarantees.
2. Requests for sensitive information such as passwords, OTPs, CVVs and banking PINs.

The rules return violation categories when a matching pattern is detected.

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/audits` | Audit a transcript |
| GET | `/api/audits` | Retrieve audit results |
| GET | `/api/audits/summary` | View safe and flagged counts |

### Example Request

```json
{
  "agentId": "agent-01",
  "customerId": "customer-01",
  "transcript": "I guarantee your loan approval."
}
```

## Running Locally

Requirements: Java 21 and Maven.

```bash
mvn spring-boot:run
```

The application runs at:

`http://localhost:8081`

## Testing

Run automated tests:

```bash
mvn test
```

Tests cover rule detection, safe conversations, multiple violations, persistence, transaction rollback and concurrent audit requests.

## Benchmark

A local in-memory benchmark processed 100,000 sample transcripts.

- Execution time: approximately 0.185 seconds
- Measured throughput: approximately 540,730 transcripts/second

This measures rule evaluation only, not full API or database throughput.

## Limitations

- Current rules use pattern matching and do not provide full semantic understanding.
- New rules and adversarial test cases are needed to improve coverage.
- The benchmark does not represent production deployment performance.
- H2 is used for local development and testing.

## Future Improvements

- Add configurable rules.
- Improve semantic detection.
- Integrate persistent production database storage.
- Add monitoring and reporting.
- Evaluate performance under realistic concurrent API workloads.
