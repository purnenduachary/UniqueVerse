# UniqueVerse — Sprint 10 Notes: API Hardening

## Sprint Status

**Status:** CLOSED  
**Scope:** API hardening, DTO boundaries, validation, pagination, parameter handling, and Planet comparison.

## 1. Planet Request DTO

`PlanetRequest` is used for Planet write operations instead of accepting the JPA entity directly.

Validation added:

- `name`: `@NotBlank`, `@Size(max = 100)`
- `interestingFact`: `@NotBlank`
- `distanceFromSunKm`: `@PositiveOrZero`
- `radiusKm`: `@PositiveOrZero`
- `massKg`: `@PositiveOrZero`
- `orbitalPeriodDays`: `@Positive`
- `rotationPeriodHours`: `@Positive`
- `type`: `@NotBlank`, `@Size(max = 50)`

Controller uses:

```java
@Valid @RequestBody PlanetRequest request
```

## 2. Validation Error Handling

Invalid request bodies return **400 Bad Request** using Spring `ProblemDetail`.

Example:

```json
{
  "type": "about:blank",
  "title": "Validation Failed",
  "status": 400,
  "detail": "One or more fields are invalid.",
  "errors": {
    "name": "must not be blank",
    "massKg": "must be greater than or equal to 0",
    "type": "must not be blank"
  }
}
```

Manually verified through Postman.

## 3. Planet Response DTO

`PlanetResponse` is returned by the Planet API instead of exposing the JPA `Planet` entity.

Benefits:

- Keeps JPA entities out of the API boundary.
- Separates the API contract from the database model.
- Controls which fields are exposed.
- Makes future API changes safer.

## 4. Planet Mapper

`PlanetMapper` handles conversions:

```text
PlanetRequest
      ↓
PlanetMapper
      ↓
Planet
```

and:

```text
Planet
   ↓
PlanetMapper
   ↓
PlanetResponse
```

Mapping logic stays outside the controller.

## 5. Controller → Service → Repository

The Planet API follows:

```text
HTTP Request
     ↓
Controller
     ↓
Request DTO
     ↓
Service
     ↓
Repository
     ↓
Database
```

Response:

```text
Database
   ↓
Entity
   ↓
Mapper
   ↓
Response DTO
   ↓
Controller
   ↓
HTTP Response
```

JPA entities remain inside the service/repository side of the application.

## 6. Pagination

Planet listing uses Spring Data `Pageable`.

Endpoint:

```http
GET /api/v1/planets
```

Responses use the custom `PageResponse` DTO:

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0
}
```

Configuration:

```properties
spring.data.web.pageable.default-page-size=10
spring.data.web.pageable.max-page-size=50
```

Therefore:

- Default page size = `10`
- Maximum page size = `50`

## 7. Pageable Defaults

The Planet controller uses:

```java
@PageableDefault(page = 0, size = 10) Pageable pageable
```

This establishes the default pagination behavior at the controller boundary.

## 8. Planet Compare Endpoint

Added:

```http
GET /api/v1/planets/compare?ids=1,2
```

Service flow:

1. Receive Planet IDs.
2. Load the planets through the repository.
3. Verify that every requested ID exists.
4. Map entities to `PlanetResponse`.
5. Return the comparison list.

Missing Planet example:

```http
GET /api/v1/planets/compare?ids=1,999
```

Expected result:

```text
404 Not Found
```

with:

```json
{
  "success": false,
  "message": "One or more planets not found"
}
```

Both missing-resource and successful comparison paths were manually verified.

## 9. Invalid Parameter Handling

Spring handles malformed request parameters at the API boundary.

Example:

```http
GET /api/v1/planets/abc
```

for an endpoint expecting a numeric ID results in a bad request.

Pagination also has a server-side maximum page size.

## 10. Manual Verification

Verified through local IntelliJ execution and Postman:

### Planet listing

```http
GET /api/v1/planets
```

`200 OK`

### Pagination cap

```http
GET /api/v1/planets?size=100
```

Server-side maximum remains enforced.

### Planet detail

```http
GET /api/v1/planets/{id}
```

Returns `PlanetResponse`.

### Filtering

```http
GET /api/v1/planets?query=earth&type=TERRESTRIAL&page=0&size=10
```

Verified successfully.

### Comparison

```http
GET /api/v1/planets/compare?ids=1,2
```

Verified successfully.

### Missing comparison Planet

```http
GET /api/v1/planets/compare?ids=1,999
```

Returns `404 Not Found`.

### Validation

Invalid Planet requests return `400 Bad Request` with structured validation errors.

## 11. Architecture After Sprint 10

```text
                    ┌──────────────────┐
                    │   HTTP Client    │
                    │    / Postman     │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │    Controller    │
                    │ DTO + Validation │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │     Service      │
                    │ Business Logic   │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │    Repository    │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │    PostgreSQL    │
                    └──────────────────┘

Response path:

PostgreSQL → Entity → Mapper → Response DTO → Controller → Client
```

## 12. Sprint 10 Checklist

| Task | Status |
|---|---|
| `PlanetRequest` + Bean Validation | ✅ |
| Verify validation errors | ✅ |
| `PlanetResponse` DTO | ✅ |
| `PlanetMapper` | ✅ |
| Controller/Service DTO flow | ✅ |
| Pagination server-side cap | ✅ |
| Remove entity exposure | ✅ |
| Invalid parameter handling | ✅ |
| Final verification | ✅ |

# Sprint 10 Verdict

**SPRINT 10 CLOSED.**

The Planet API now has:

- DTO-based request/response boundaries
- Bean Validation
- Structured validation errors
- Entity-to-DTO mapping
- Server-side pagination limits
- Planet comparison
- Not-found handling
- No direct JPA entity exposure from the API

### Scope boundary

Sprint 10 is complete.

APOD persistence, Google OIDC, rate limiting, and the deferred testing/hardening work are **not Sprint 10 tasks**.
