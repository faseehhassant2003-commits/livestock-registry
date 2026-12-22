# Livestock Registry

A Spring Boot REST API project for managing farmers, livestock animals, and vaccination records.

## Project purpose

This application is being developed as a livestock registry assessment project. It is designed to organize farmer records and, in later modules, link animals and vaccination information to those farmers.

## Technology stack

- Java 21
- Spring Boot 3.5.16
- Maven
- Spring Web
- Spring Data JPA
- H2 in-memory database
- Jakarta Bean Validation
- JUnit 5 and Mockito (testing)

## Architecture

The application follows a layered architecture:

```text
Client / Postman
      |
      v
REST Controller
      |
      v
Service
      |
      v
Repository
      |
      v
H2 Database
```

- **Controller:** receives HTTP requests, reads request data, and returns HTTP responses.
- **Service:** contains application and business logic.
- **Repository:** uses Spring Data JPA to access persisted data.
- **Entity:** represents data stored in the database.
- **Global exception handler:** converts known application exceptions and validation failures into HTTP responses.

## Current project structure

```text
src/
└── main/
    ├── java/com/somlits/livestockregistry/
    │   ├── LivestockRegistryApplication.java
    │   ├── exception/
    │   │   ├── DuplicateResourceException.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   └── ResourceNotFoundException.java
    │   └── farmer/
    │       ├── controller/
    │       │   └── FarmerController.java
    │       ├── entity/
    │       │   └── Farmer.java
    │       ├── repository/
    │       │   └── FarmerRepository.java
    │       └── service/
    │           └── FarmerService.java
    └── resources/
        └── application.properties
```

## Implemented functionality

### Farmer module

- Create a farmer.
- Retrieve all farmers.
- Retrieve a farmer by ID.
- Retrieve farmers by status.
- Update farmer details.
- Activate and deactivate a farmer.
- Delete a farmer.
- Validate required fields and the 10-digit mobile number.
- Reject duplicate mobile numbers with HTTP 409 Conflict.
- Return HTTP 404 Not Found when a farmer does not exist.

### Farmer API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/farmers` | Create farmer |
| GET | `/api/farmers` | Get all farmers |
| GET | `/api/farmers/{id}` | Get farmer by ID |
| GET | `/api/farmers/status/{status}` | Filter by status |
| PUT | `/api/farmers/{id}` | Update farmer |
| PATCH | `/api/farmers/{id}/deactivate` | Deactivate farmer |
| PATCH | `/api/farmers/{id}/activate` | Activate farmer |
| DELETE | `/api/farmers/{id}` | Delete farmer |

## Running the application

### Prerequisites

- JDK 21
- Maven (or the Maven wrapper, if added)
- IntelliJ IDEA or another Java IDE

### Run

Open the project in IntelliJ IDEA and run `LivestockRegistryApplication.java`.

The application uses port 8080 by default.

### Database

The current development database is H2 in-memory:

- JDBC URL: `jdbc:h2:mem:livestockdb`
- Username: `sa`
- Password: blank
- H2 console: `/h2-console`

Because this is an in-memory database, its records are cleared when the application restarts.

## Error handling

The global exception handler currently handles:

- Resource not found: HTTP 404
- Duplicate resource: HTTP 409
- Request validation failure: HTTP 400

## Planned work

The following assessment areas are not yet implemented:

- Farmer pagination and any remaining required filters.
- Animal registration, retrieval, and business validations.
- Vaccination records and vaccination history.
- Tier 2 operations such as animal death, transfer, due-vaccination lookup, and farmer summary.
- Additional automated unit and controller tests.
- API documentation and final assessment review.

This section will be updated as each feature is implemented and tested.

## Version control

The source code is maintained in Git and hosted on GitHub:

https://github.com/faseehhassant2003-commits/livestock-registry

Meaningful feature changes should be committed separately so the project history shows its development progress.