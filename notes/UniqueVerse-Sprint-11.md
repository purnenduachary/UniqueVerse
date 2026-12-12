# UniqueVerse — Sprint 11

**Repository:** [purnenduachary/UniqueVerse](https://github.com/purnenduachary/UniqueVerse)  
**Branch inspected:** `main`  
**Latest GitHub commit inspected:** [`fd038619`](https://github.com/purnenduachary/UniqueVerse/commit/fd0386193ae6519605e0658940fb97b50d2abc35)  
**Commit message:** `feat: complete APOD favorites and refresh token authentication`  
**Commit date:** 12 December 2026

> This document reflects the latest GitHub `main` snapshot inspected for Sprint 11. Where the repository contents and the reported local progress differ, the discrepancy is called out rather than silently treating the feature as pushed.

---

## Sprint 11 — Scope

Sprint 11 covers the APOD Favorites feature and the Refresh Token Authentication work being tracked alongside it.

## 1. APOD Favorites

### 1.1 Favorite response DTO

Added:

`uniqueverse/src/main/java/com/uniqueverse/favorite/dto/ApodFavoriteResponse.java`

The DTO returns APOD information without exposing the JPA favorite entity or its user relationship:

- `date`
- `title`
- `explanation`
- `mediaType`
- `url`
- `hdurl`
- `copyright`
- `favoritedAt`

### 1.2 Service layer

Updated:

`uniqueverse/src/main/java/com/uniqueverse/favorite/service/ApodFavoriteService.java`

The `getFavorites(String username)` method:

- Loads favorites for the authenticated username.
- Orders favorites by creation time, newest first.
- Maps each favorite's `ApodEntry` into `ApodFavoriteResponse`.
- Includes the favorite timestamp as `favoritedAt`.
- Uses a read-only transaction.

The service also supports adding and removing a favorite for a user and APOD date.

### 1.3 Controller layer

Added:

`uniqueverse/src/main/java/com/uniqueverse/favorite/controller/ApodFavoriteController.java`

Base route:

`/api/v1/favorites/apod`

| Method | Endpoint | Behavior |
|---|---|---|
| PUT | `/api/v1/favorites/apod/{date}` | Add an APOD to the authenticated user's favorites |
| GET | `/api/v1/favorites/apod` | Return the authenticated user's APOD favorites |
| DELETE | `/api/v1/favorites/apod/{date}` | Remove an APOD from the authenticated user's favorites |

The controller obtains the username from Spring Security's `Authentication` object.

### 1.4 Persistence

Added Flyway migration:

`uniqueverse/src/main/resources/db/migration/V10__create_apod_favorites_table.sql`

The migration creates `apod_favorites` with:

- A generated primary key.
- A foreign key to `users(id)`.
- A foreign key to `apod_entries(date)`.
- A `created_at` timestamp.
- A unique constraint on `(user_id, apod_date)` to prevent duplicate favorites for the same user and APOD.
- An index on `user_id`.

### 1.5 APOD service integration

Updated:

`uniqueverse/src/main/java/com/uniqueverse/apod/service/ApodService.java`

The service now exposes `getApodEntry(LocalDate date)` for favorite operations. It reuses a persisted APOD entry when available and fetches/persists the requested APOD from NASA when it is not cached. The date-based APOD flow retains its cached-data fallback behavior when NASA is unavailable.

### 1.6 Manual verification reported

The user reported that the following Postman requests worked with a valid JWT:

| Method | Endpoint | Expected response |
|---|---|---|
| PUT | `/api/v1/favorites/apod/2026-12-12` | `204 No Content` |
| GET | `/api/v1/favorites/apod` | `200 OK` with APOD DTO data |
| DELETE | `/api/v1/favorites/apod/2026-12-12` | `204 No Content` |

The GET response includes APOD details and `favoritedAt`.

Additional cases such as duplicate submissions, unauthenticated access, and cross-user isolation were discussed as checks. They are **not marked individually verified** in this document because the available conversation did not confirm the result of each one.

---

## 2. Refresh Token Authentication

**User-reported status: completed.**

The latest GitHub commit message includes `refresh token authentication`, but the inspected `main` branch source does not currently substantiate that implementation:

- `AuthController.java` exposes `/register`, `/login`, and `/me`; no refresh or logout endpoint is present in the fetched file.
- `AuthService.java` login currently generates and returns an access JWT through `JwtService`; the fetched implementation does not create or return a refresh token.
- The latest commit diff inspected contains APOD Favorites files and the APOD service update, but no refresh-token entity, repository, service, controller endpoint, or refresh-token migration.

Therefore, Refresh Token Authentication is recorded as **reported complete locally / not confirmed in the inspected GitHub main snapshot**. Verify that the relevant files and migration are committed and pushed before treating the GitHub repository as up to date.

---

## 3. Sprint 11 status

| Work item | Status |
|---|---|
| `ApodFavoriteResponse` DTO | Present on GitHub `main` |
| Favorites service DTO mapping | Present on GitHub `main` |
| Favorites controller endpoints | Present on GitHub `main` |
| Flyway V10 favorites migration | Present on GitHub `main` |
| APOD entry persistence integration | Present on GitHub `main` |
| PUT / GET / DELETE Postman smoke test | User-reported working |
| Refresh Token Authentication | User-reported complete; implementation not confirmed in inspected GitHub `main` |
| Additional edge-case/integration tests | Intentionally deprioritized |
| Sprint 11 documentation | This document |

## 4. Latest GitHub commit

[`fd038619 — feat: complete APOD favorites and refresh token authentication`](https://github.com/purnenduachary/UniqueVerse/commit/fd0386193ae6519605e0658940fb97b50d2abc35)

The commit diff includes the APOD Favorites DTO, controller, entity, repository, service, V10 migration, and APOD service changes.

## 5. Delivery notes

The current priority is to keep the project moving toward MVP completion.

- Avoid reopening completed features without a concrete defect.
- Keep additional testing focused on critical blockers.
- Do not describe untested edge cases as verified.
- Ensure all intended local changes are committed and pushed.
- Reconcile the Refresh Token Authentication discrepancy with the GitHub `main` branch.

## 6. Next action

Confirm whether the Refresh Token Authentication implementation is present in the local working tree but missing from GitHub. If so, push those files and the associated migration. Then continue with the next item in the existing UniqueVerse roadmap.
