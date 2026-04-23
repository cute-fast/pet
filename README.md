# Pet Management API

Simple CRUD REST API for managing pets. Built with Spring Boot 3.4 and Java 17.

## How to run

You just need Java 17+ installed. The Maven wrapper handles the rest.

```bash
./mvnw spring-boot:run
```

The app starts at http://localhost:8080. There's also an H2 console at `/h2-console` if you want to poke around the database (JDBC URL: `jdbc:h2:mem:petdb`, user: `sa`, no password).

Three sample pets are seeded on startup so you don't start with an empty database.

### Docker

```bash
docker build -t pet-management .
docker run -p 8080:8080 pet-management
```

## Tests

```bash
./mvnw test
```

## API docs

Swagger UI is available at http://localhost:8080/swagger-ui.html once the app is running. You can browse and test all endpoints from there.

## Endpoints

```
POST   /api/pets            - create a pet
GET    /api/pets            - list all pets (paginated)
GET    /api/pets?species=Dog - filter by species
GET    /api/pets?page=0&size=5 - pagination params
GET    /api/pets/{id}       - get one pet
PUT    /api/pets/{id}       - update a pet
DELETE /api/pets/{id}       - delete a pet
```

The list endpoint returns a paginated response. Default is page 0 with 10 items. The response includes `content`, `totalElements`, `totalPages`, etc.

Example body for POST/PUT:

```json
{
  "name": "Buddy",
  "species": "Dog",
  "age": 3,
  "ownerName": "Alice"
}
```

`name` and `species` are required. `age` must be >= 0 if provided. `ownerName` is optional.

## Design decisions

**Repository abstraction** — The service layer depends on a `PetRepository` interface, not on Spring Data JPA directly. There are two implementations behind it:

- `JpaPetRepositoryAdapter` (activated with `spring.profiles.active=jpa`) — delegates to Spring Data JPA, backed by H2
- `MongoPetRepositoryAdapter` (activated with `spring.profiles.active=mongo`) — in-memory implementation simulating a document store

The idea is that swapping the database only requires writing a new adapter and changing the active profile. The service and controller layers don't need to change.

**DTOs** — Request and response objects are separate from the JPA entity. A `PetMapper` component handles the conversion so the mapping logic doesn't leak into the service.

**Error handling** — A `@RestControllerAdvice` catches validation errors and not-found exceptions, returning structured JSON error responses instead of Spring's default HTML error page.

**Pagination** — The list endpoint uses Spring's `Pageable` to avoid loading the entire table into memory. Clients can control page size and offset via query parameters.

**CORS** — Configured globally for `/api/**` so frontend clients on different origins can call the API without issues.

## Tech

- Java 17, Spring Boot 3.4.4
- Spring Web, Spring Data JPA, Bean Validation
- H2 (in-memory)
- Springdoc OpenAPI (Swagger UI)
- JUnit 5, Mockito
