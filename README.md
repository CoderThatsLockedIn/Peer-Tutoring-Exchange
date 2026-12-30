# Peer Tutoring Exchange

A Spring Boot REST API for a directory of tutors (`TutorProfile`) and the tutoring listings they offer (`TutoringOffer`). Built for SST Lab 02 / Lab 03.

**Stack:** Java 17, Spring Boot, Spring Web, Spring Data JPA, Jakarta Bean Validation, PostgreSQL, Maven.

## Setup

### 1. Prerequisites
- JDK 17+
- PostgreSQL running locally
- (Maven is not required; the project ships with the Maven wrapper)

### 2. Create the database
```sql
CREATE DATABASE peer_tutoring_exchange;
```

### 3. Configure `src/main/resources/application.properties`
```properties
spring.application.name=PeerTutoringExchange

spring.datasource.url=jdbc:postgresql://localhost:5432/peer_tutoring_exchange
spring.datasource.username=YOUR_DB_USER
spring.datasource.password=YOUR_DB_PASSWORD

spring.jpa.hibernate.ddl-auto=update
```
Tables (`tutors`, `tutor_subject_tags`, `tutoring_offers`, `offer_topic_tags`) are created automatically on startup. Do not commit real credentials.

### 4. Run
```bash
./mvnw spring-boot:run        # Windows: .\mvnw spring-boot:run
```
The API is served at `http://localhost:8080`.

## Endpoints

### Profiles — `/api/profiles`
| Method | Path | Java method | Success |
|---|---|---|---|
| POST | `/api/profiles` | `create` | 201 |
| GET | `/api/profiles?page=0&size=10` | `findAll` | 200 |
| GET | `/api/profiles/{id}` | `findById` | 200 |
| PUT | `/api/profiles/{id}` | `replace` | 200 |
| PATCH | `/api/profiles/{id}` | `patch` | 200 |
| GET | `/api/profiles/search?tag=java&page=0&size=10` | `searchByTag` | 200 |

### Listings — `/api/listings`
| Method | Path | Java method | Success |
|---|---|---|---|
| POST | `/api/listings` | `create` | 201 |
| GET | `/api/listings?page=0&size=10` | `findAll` | 200 |
| GET | `/api/listings/{id}` | `findById` | 200 |
| PUT | `/api/listings/{id}` | `replace` | 200 |
| PATCH | `/api/listings/{id}` | `patch` | 200 |
| GET | `/api/listings/search?tag=collections&page=0&size=10` | `searchByTag` | 200 |
| GET | `/api/listings/by-owner/{ownerId}?page=0&size=10` | `findByOwnerId` | 200 |

All collection endpoints accept `page` (default 0, min 0) and `size` (default 10, range 1–100), and are sorted by ID ascending.

## Request examples

**Create a profile**
```http
POST /api/profiles
Content-Type: application/json

{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "tags": ["java"]
}
```

**Create a listing**
```http
POST /api/listings
Content-Type: application/json

{
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "tags": ["collections"],
  "ownerId": 1
}
```

**Patch (only the supplied fields change)**
```http
PATCH /api/profiles/1
Content-Type: application/json

{ "bio": "Teaches Java and data structures" }
```

**Paginated response shape**
```json
{
  "content": [ { "id": 1, "name": "Asha Rao", "email": "asha@example.test", "bio": "Teaches Java to beginners", "tags": ["java"] } ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

**Error response shape**
```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": { "email": "must be a well-formed email address" }
}
```

## Validation rules

| Data | Rule |
|---|---|
| Profile `name`, listing `title` | Required; 2–100 characters after trimming |
| `email` | Required; valid format; at most 254 characters |
| Profile `bio`, listing `description` | Required; 5–1000 characters after trimming |
| `tags` | Array required; 0–10 tags, each 1–40 characters after trimming |
| `ownerId` | Required on listing create/replace; positive integer |
| Path IDs | Must be positive |
| `tag` (search) | Required; 1–40 characters after trimming |

## DTO decisions
- Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest` and `Response` DTOs per resource; entities never leave the service layer.
- **PUT** supplies the full editable state; same rules as create.
- **PATCH** changes only supplied fields. Omitted fields are preserved. An explicit `null` for a required field is rejected with 400. `"tags": []` clears the tags. `{}` is a valid no-op.
- Emails are checked case-insensitively for duplicates and also protected by a database unique constraint.
- Tag search matches a complete tag, ignoring case, and returns each record once.

## Status codes
| Code | When |
|---|---|
| 200 | Successful read or update |
| 201 | Successful create |
| 400 | Invalid input, malformed JSON, wrong parameter type, missing parameter |
| 404 | Profile/listing not found, or unknown owner ID |
| 409 | Contact email already belongs to another profile |
| 500 | Unexpected error (`{"message": "Internal server error"}`) |

Errors are produced centrally by `GlobalExceptionHandler`. 405 and 415 keep their own status codes.

## Project structure
```
src/main/java/com/example/PeerTutoringExchange
├── controller   REST controllers
├── service      business logic, DTO mapping
├── repository   Spring Data JPA repositories
├── model        JPA entities
├── dto          request / response DTOs
├── exception    custom exceptions + GlobalExceptionHandler
└── validation   @TrimmedSize constraint
```

## Verification results
_Fill this in after testing against the running app._

| Check | Result |
|---|---|
| Create / list / get / replace / patch / search (profiles) | |
| Create / list / get / replace / patch / search / by-owner (listings) | |
| PATCH one field preserves the rest | |
| Mixed-case tag search (e.g. `JAVA`) | |
| No results and out-of-range page return empty `content` | |
| Invalid input, bad ID, bad paging → 400 | |
| Missing record, unknown owner → 404 | |
| Duplicate email → 409 | |
| Malformed JSON → 400 | |
| Simulated unexpected exception → safe 500 | |
| Data survives an application restart | |

## Postman / request checklist
_Add your exported Postman collection to the repository (e.g. `postman/PeerTutoringExchange.postman_collection.json`) and link it here._
