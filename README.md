# Livestock Registry

A Spring Boot REST API for managing farmers, livestock animals, and animal vaccination records. This repository is the Livestock Registry assessment project.

## Technology stack

- Java 21
- Spring Boot 3.5.16
- Maven Wrapper (Maven 3.9.9)
- Spring Web and Spring Data JPA
- H2 in-memory database
- Jakarta Bean Validation
- JUnit 5, Mockito, and MockMvc
- Springdoc OpenAPI / Swagger UI
- SLF4J application logging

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
| GET | `/api/v1/farmers/{id}/summary` | Get database-computed animal counts for a farmer |

Farmer validation includes required fields and mobile number validation. Duplicate mobile numbers are rejected. Farmer status is represented by the `FarmerStatus` enum (`ACTIVE` or `INACTIVE`) and stored as a string using JPA `@Enumerated(EnumType.STRING)`. New farmers default to `ACTIVE`. A farmer who owns living animals cannot be deactivated.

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

Vaccination registration validates the request and rejects vaccination records for deceased animals. The API also provides a due-vaccinations endpoint for upcoming records.

### Due Vaccinations API

Base path: `/api/v1/vaccinations`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/vaccinations/due?withinDays=7` | Get vaccinations due today or within the next 7 days |

The optional `withinDays` query parameter defaults to 7 and must be zero or greater. The endpoint returns records for ALIVE animals with `nextDueDate` between today and today plus `withinDays`, inclusive, ordered by due date. Overdue records are excluded. Negative values return `400 Bad Request`.

Examples:
- `GET /api/v1/vaccinations/due?withinDays=0` - due today.
- `GET /api/v1/vaccinations/due?withinDays=30` - due today through the next 30 days.

To see all vaccination records for a particular animal, use `GET /api/v1/animals/{animalId}/vaccinations`. There is no global GET endpoint at `/api/v1/vaccinations`.

### Seed vaccination data

Dates are calculated relative to the day the database is seeded. IDs below assume a fresh database.

| Vaccination ID | Vaccine | Animal ID | Species | Next due date |
|---|---|---|---|---|
| 1 | FMD Vaccine | 1 | Cow | 30 days ago |
| 2 | PPR Vaccine | 2 | Goat | Today |
| 3 | HS Vaccine | 3 | Buffalo | In 30 days |
| 4 | FMD Vaccine | 4 | Sheep | 7 days ago |

All four records have a vaccination date 60 days before seeding and administered-by value `Dr. Kumar`. With fresh seed data, the 7-day due endpoint should return PPR (ID 2); the 30-day endpoint should return PPR and HS (IDs 2 and 3).

## Application logging

The application uses SLF4J logging in `FarmerService`, `AnimalService`, and `VaccinationService`. Each service has its own class-specific logger.

Meaningful messages are recorded at appropriate levels:
- **INFO:** successful or normal service operations, such as creating, retrieving, updating, listing, changing status, and transferring records.
- **WARN:** business-rule or validation-related operations that are rejected, such as duplicate farmer mobile numbers, duplicate animal tags, inactive farmers, invalid animal transfers, and invalid vaccination attempts.

Logging is implemented at the service layer to record important application operations and business-rule outcomes. Automatic logging of every incoming HTTP request is not configured because it is not required by this assessment.

## Running the application

### Prerequisites

- JDK 21
- Internet connection for the first Maven Wrapper run (to download Maven, if not already cached)

### Start on Windows PowerShell

From the project root, run:

```powershell
.\mvnw.cmd spring-boot:run
```

### Start on macOS / Linux

```bash
./mvnw spring-boot:run
```

Alternatively, run `LivestockRegistryApplication.java` from the IDE.

The application starts on port 8080 by default.

On startup, `DataInitializer` inserts sample data (2 farmers, 4 animals, and 4 vaccinations) when the farmer table is empty. The sample vaccinations include overdue dates, a date due today, and a future due date so the due-vaccinations endpoint can be checked in Swagger. It skips seeding when at least one farmer already exists.

## API documentation

After starting the application, open Swagger UI:

- `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Running tests

Run all tests on Windows PowerShell:

```powershell
.\mvnw.cmd test
```

Run the clean verification build:

```powershell
.\mvnw.cmd clean verify
```

On macOS / Linux, use `./mvnw test` and `./mvnw clean verify`.

The current test suite contains **22 tests**:
- Animal controller tests: 5 (successful registration, invalid tag validation, and invalid pagination parameter checks)
- Animal service tests: 7 (business-rule checks, including active-farmer registration and transfer checks)
- Farmer controller tests: 6 (invalid pagination, malformed JSON, unsupported HTTP method, and database constraint conflict responses)
- Farmer service tests: 2 (farmer deactivation business rule)
- Vaccination service test: 1 (deceased animal validation)
- Application context test: 1

The latest automated test run completed successfully with 22 tests, 0 failures, and 0 errors.

## Database configuration

The project uses an H2 in-memory database for development and assessment.

- JDBC URL: `jdbc:h2:mem:livestockdb`
- Username: `sa`
- Password: blank
- H2 console: `http://localhost:8080/h2-console`

Database records are cleared when the application stops because the database is in memory. The H2 console uses the JDBC URL above.

## HTTP error handling

The global exception handler returns a consistent JSON error response containing the timestamp, HTTP status, error name, message, and request path.

It handles:
- `400 Bad Request` for request validation failures, malformed JSON, invalid request values, invalid pagination parameters, and negative withinDays values
- `404 Not Found` when a requested resource does not exist
- `405 Method Not Allowed` when an HTTP method is not supported by an endpoint
- `409 Conflict` for duplicate resources and database integrity constraint violations
- `422 Unprocessable Entity` for business-rule violations that prevent the requested operation

The `fieldErrors` array is included for request DTO validation failures and omitted for other error types.

## Review follow-up

After the assessment review, invalid pagination parameters on both `GET /api/v1/animals` and `GET /api/v1/farmers` were addressed. Both endpoints now validate that `page` is 0 or greater and `size` is at least 1. Invalid values return `400 Bad Request` through the global exception handler instead of causing an unhandled server error. Three MockMvc tests cover invalid pagination values for each endpoint.

The error response format was also standardized. Malformed JSON now returns a structured `400 Bad Request` response, and unsupported HTTP methods return a structured `405 Method Not Allowed` response. MockMvc tests cover both cases, and both responses were manually checked using Postman.

Database integrity constraint violations are now handled as `409 Conflict` by the global exception handler. This covers the race-condition case where two simultaneous requests pass the service-level duplicate check, but the database unique constraint rejects one of them during saving. A MockMvc test verifies that a database integrity exception produces the standard 409 response. A manual concurrent farmer-registration test also passed: one request returned `201 Created` and the other returned `409 Conflict`, instead of `500 Internal Server Error`.

Farmer status was changed from a plain `String` to the `FarmerStatus` enum with `ACTIVE` and `INACTIVE` values. Animal creation and transfer checks also compare against this enum, keeping the active-farmer business rule consistent. The enum is persisted using `@Enumerated(EnumType.STRING)`. The Farmer entity, status request and response DTOs, repository queries, service methods, controller filter parameter, and affected tests were updated. The API continues to represent these enum values as JSON strings, so the status names remain `ACTIVE` and `INACTIVE`.

FarmerService now uses a class-level read-only transaction by default, with write transactions on create, update, and status update operations. AnimalService and VaccinationService already had appropriate transaction boundaries, so no transaction changes were needed there.

## Assessment status

Completed:
- Farmer, Animal, and Vaccination APIs
- Pagination and filtering on Animal and Farmer listing endpoints, with validation for invalid page and size values
- Implemented service business rules and request validation
- 22 automated tests, including controller and service tests
- Standardized error responses for validation failures, malformed JSON, unsupported HTTP methods, and database integrity constraint violations
- Farmer status uses a `FarmerStatus` enum with `ACTIVE` and `INACTIVE` values
- Swagger UI / OpenAPI endpoint is available
- Maven Wrapper
- SLF4J application logging in all three service classes, with INFO and WARN messages for important operations and business-rule outcomes
- Manual Postman checks for farmer listing and creation, animal listing and creation, vaccination registration and history retrieval, malformed JSON, unsupported HTTP method handling, and concurrent duplicate farmer registration (201 and 409)
- README setup and usage documentation
- Startup sample data: 2 farmers, 4 animals, and 4 vaccination records for Swagger testing
- Farmer Summary API returns the farmer ID, total animal count, and a species-wise breakdown (`bySpecies`), calculated using a grouped database query.

Additional test coverage:
- Due-vaccinations endpoint has been manually checked in Swagger; dedicated automated tests have not been added.

Optional final checks:
- Verify the H2 console can connect using the JDBC URL above.
- Run `.\mvnw.cmd clean verify` and confirm the build passes.
- Review the final Git status and push any final changes when ready.

## Version control

GitHub repository: https://github.com/faseehhassant2003-commits/livestock-registry

Feature work is organized into meaningful Git commits.

## Farmer response DTO boundary

FarmerService now returns `FarmerResponse` DTOs for farmer creation, retrieval, listing, filtering, updating, and status updates. The service maps persisted `Farmer` entities to response DTOs, so FarmerController no longer performs entity-to-response conversion. The repository remains responsible for database access and persistence; this change only moves response mapping into the service layer.

The Farmer endpoints were manually checked in Postman after this refactoring:
- `POST /api/v1/farmers` — created a farmer and returned `201 Created`.
- `GET /api/v1/farmers` — returned the paginated farmer list.
- `GET /api/v1/farmers/{id}` — returned one farmer.
- `PUT /api/v1/farmers/{id}` — updated farmer details.
- `PATCH /api/v1/farmers/{id}/status` — changed the farmer status from `ACTIVE` to `INACTIVE`.

The API response JSON fields remain unchanged; only the internal responsibility for mapping the entity to the response DTO moved from the controller to the service.


## Animal response DTO boundary

AnimalService now returns `AnimalResponse` DTOs for animal creation, retrieval, listing, status updates, and transfers. The service maps saved or retrieved `Animal` entities to response DTOs before returning. AnimalController therefore returns the service response directly and no longer converts `Animal` entities into DTOs. The repository remains responsible for database access and persistence; this change only moves response mapping into the service layer.

The existing animal business rules and API response fields were kept unchanged. The Animal controller test was updated to mock the new service return type. The full automated test suite was run after this change; all 22 tests passed. Animal endpoints have not yet been manually rechecked in Postman after this refactoring.


## Swagger endpoint documentation

All three API controllers include OpenAPI annotations so that the Swagger UI describes the available endpoints and their expected HTTP responses.

- **Farmer APIs** (`/api/v1/farmers`): The controller is grouped with the `Farmer APIs` tag. Each endpoint has an operation summary and descriptions of its documented success and error responses.
- **Animal APIs** (`/api/v1/animals`): The controller is grouped with the `Animal APIs` tag. The documentation describes animal registration, listing and filtering, retrieval, status updates, and transfers, including relevant validation and business-rule responses.
- **Vaccination APIs** (`/api/v1/animals/{animalId}/vaccinations`): The controller is grouped with the `Vaccination APIs` tag. The documentation describes vaccination registration and history retrieval, including validation, missing-animal, and business-rule responses.

Open Swagger UI at `http://localhost:8080/swagger-ui/index.html` while the application is running. Expand each group to inspect the endpoint summaries and documented response codes. The OpenAPI JSON is available at `http://localhost:8080/v3/api-docs`.

These annotations document the existing API behavior; they do not change the endpoint URLs, request/response DTOs, or business logic.

[executed on device: faseehpc (15a2254c-e22a-44ad-bc93-6d53b681a0fd)]
