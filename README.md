# Livestock Registry

A Spring Boot REST API for managing farmers, livestock animals, and animal vaccination records. This repository is the Livestock Registry assessment project.

## Technology stack

- Java 21
- Spring Boot 3.5.16
- Maven
- Spring Web and Spring Data JPA
- H2 in-memory database
- Jakarta Bean Validation
- JUnit 5, Mockito, and MockMvc

## Architecture

The application uses a layered architecture:

```text
HTTP client (Postman)
       |
       v
Controller  - handles HTTP requests and responses
       |
       v
Service     - applies business rules
       |
       v
Repository  - accesses data using Spring Data JPA
       |
       v
H2 database
```

Entities represent persisted data. DTOs define request and response payloads. The global exception handler converts application errors and validation failures into HTTP responses.

## Implemented functionality

### Farmer API

Base path: `/api/v1/farmers`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/farmers` | Register a farmer |
| GET | `/api/v1/farmers` | List farmers with pagination and optional status filter |
| GET | `/api/v1/farmers/{id}` | Get a farmer by ID |
| PUT | `/api/v1/farmers/{id}` | Update farmer details |
| PATCH | `/api/v1/farmers/{id}/status` | Update farmer status |
| DELETE | `/api/v1/farmers/{id}` | Delete a farmer |

Farmer validation includes required fields and mobile number validation. Duplicate mobile numbers are rejected. A farmer who owns living animals cannot be deactivated.

### Animal API

Base path: `/api/v1/animals`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/animals` | Register an animal |
| GET | `/api/v1/animals` | List animals with pagination and optional species, status, and farmer filters |
| GET | `/api/v1/animals/{id}` | Get an animal by ID |
| PATCH | `/api/v1/animals/{id}/status` | Update animal status |
| POST | `/api/v1/animals/{id}/transfer` | Transfer an animal to another farmer |

Animal registration validates request fields, including a 12-digit tag number. Business rules prevent invalid transfers, including transfers of deceased animals, transfers to inactive farmers, and transfers to the current owner. A deceased animal cannot be changed back to alive.

### Vaccination API

Base path: `/api/v1/animals/{animalId}/vaccinations`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/animals/{animalId}/vaccinations` | Register a vaccination |
| GET | `/api/v1/animals/{animalId}/vaccinations` | Get vaccination history for an animal |

Vaccination registration validates the request and rejects vaccination records for deceased animals.

## Running the application

### Prerequisites

- JDK 21
- Maven 3.x
- IntelliJ IDEA or another Java IDE (optional)

### Start

From the project root, run:

```bash
mvn spring-boot:run
```

Alternatively, run `LivestockRegistryApplication.java` from the IDE.

The application starts on port 8080 by default.

## Running tests

Run all tests:

```bash
mvn test
```

Run the clean verification build:

```bash
mvn clean verify
```

The current test suite contains 9 tests:
- Animal controller tests: 2 (successful registration and invalid tag validation)
- Animal service tests: 5 (business-rule checks)
- Vaccination service tests: 1 (deceased animal validation)
- Application context test: 1

The clean verification build was run successfully with 9 tests, 0 failures, and 0 errors.

If the `mvn` command is not available in PowerShell, use the Maven installation configured in IntelliJ IDEA or add Maven's `bin` directory to the Windows PATH.

## Database configuration

The project uses an H2 in-memory database for development and assessment.

- JDBC URL: `jdbc:h2:mem:livestockdb`
- Username: `sa`
- Password: blank
- H2 console: `http://localhost:8080/h2-console`

Database records are cleared when the application restarts because the database is in memory.

## HTTP error handling

The global exception handler maps known conditions to HTTP responses, including:
- `400 Bad Request` for request validation failures
- `404 Not Found` when a requested resource does not exist
- `409 Conflict` for duplicate resources and business-rule conflicts

## Assessment status and remaining work

Implemented: Farmer, Animal, and Vaccination APIs; pagination and filtering currently provided by the listing endpoints; service business rules; and the current automated test suite.

Still to verify or complete before final submission:
- Add and verify the Maven Wrapper (`mvnw` / `mvnw.cmd`) if required by the submission environment.
- Configure and verify Swagger/OpenAPI documentation.
- Perform final manual checks of the H2 console and API endpoints.
- Review the assessment requirements for any additional Tier 2 operations not implemented in this version.

## Version control

GitHub repository: https://github.com/faseehhassant2003-commits/livestock-registry

Feature work is organized into meaningful Git commits.
