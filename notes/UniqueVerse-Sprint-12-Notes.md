# UniqueVerse --- Sprint 12 Notes

## Moon Explorer API Integration

**Sprint:** 12\
**Module:** Moon Explorer\
**Status:** Implemented locally; the developer confirmed both daily and
phases endpoints working.\
**Stack:** Spring Boot 4 / Spring Framework 7, `RestClient`, Jackson 3

## 1. Objective

Integrate the U.S. Naval Observatory (USNO) API into UniqueVerse and
expose lunar information through backend REST endpoints:

-   Daily Moon data for a date and geographic coordinates.
-   Upcoming lunar phase events.

The implementation follows the layered flow:

`Controller → Service → External API Client → USNO API`

DTOs keep the application's response contract separate from the
provider's raw JSON.

## 2. External API

**Provider:** U.S. Naval Observatory (USNO)\
**Base URL:** `https://aa.usno.navy.mil`

  Purpose           Endpoint                  Query parameters
  ----------------- ------------------------- ------------------------
  Daily Moon data   `/api/rstt/oneday`        `date`, `coords`, `tz`
  Upcoming phases   `/api/moon/phases/date`   `date`, `nump`

The daily endpoint receives coordinates as `latitude,longitude`;
timezone is a numeric offset.

## 3. Package Structure

``` text
com.uniqueverse.moon
├── client
│   └── UsnoMoonClient
├── controller
│   └── MoonController
├── dto
│   ├── MoonDailyResponse
│   ├── MoonPhaseResponse
│   └── MoonPhaseEvent
└── service
    └── MoonService
```

## 4. External API Client --- `UsnoMoonClient`

**Package:** `com.uniqueverse.moon.client`

Responsibilities: - Build requests to USNO. - Configure and use Spring
`RestClient`. - Keep external HTTP communication outside the service
layer.

HTTP timeouts: - Connection timeout: 3 seconds. - Read timeout: 5
seconds.

Daily request:

``` http
GET https://aa.usno.navy.mil/api/rstt/oneday
```

Parameters: `date`, `coords`, `tz`.

Upcoming phases request:

``` http
GET https://aa.usno.navy.mil/api/moon/phases/date
```

Parameters: `date`, `nump`.

## 5. DTOs

### `MoonDailyResponse`

``` java
MoonDailyResponse(
    String date,
    double latitude,
    double longitude,
    double illuminationPercent,
    String currentPhase,
    String moonrise,
    String moonset,
    String moonTransit,
    String closestPhase
)
```

### `MoonPhaseResponse`

``` java
MoonPhaseResponse(
    String startDate,
    List<MoonPhaseEvent> phases
)
```

### `MoonPhaseEvent`

``` java
MoonPhaseEvent(
    String phase,
    int year,
    int month,
    int day,
    String time
)
```

## 6. Service Layer --- `MoonService`

**Package:** `com.uniqueverse.moon.service`

Responsibilities: - Call `UsnoMoonClient`. - Extract fields from the
provider response. - Map provider data into application DTOs. -
Translate external API failures into a service-unavailable response.

### Daily data mapping

The service reads `properties.data` and maps:

  USNO field                 Application field
  -------------------------- -----------------------
  `fracillum`                `illuminationPercent`
  `curphase`                 `currentPhase`
  `moondata` rise event      `moonrise`
  `moondata` set event       `moonset`
  `moondata` transit event   `moonTransit`
  `closestphase.phase`       `closestPhase`

The service inspects the `moondata` events to identify rise, set and
transit.

### Illumination parsing

USNO returns illumination as text with a percent sign, for example:

``` json
{
  "fracillum": "31%"
}
```

Calling `JsonNode.asDouble()` directly fails for this formatted value.
The working parsing approach is:

``` java
String illuminationText = data.path("fracillum").asText();

double illumination = Double.parseDouble(
    illuminationText.replace("%", "").trim()
);
```

The result is already a percentage. Do not multiply it by 100 again.

### Upcoming phases mapping

The service reads the `phasedata` array and maps each event to
`MoonPhaseEvent`, then returns the events in `MoonPhaseResponse`.

### Error handling

The service catches `RestClientException` and translates external API
failures into `HttpStatus.SERVICE_UNAVAILABLE`.

## 7. Controller Layer --- `MoonController`

**Package:** `com.uniqueverse.moon.controller`\
**Base path:** `/api/v1/moon`

### Daily Moon data

``` http
GET /api/v1/moon/daily
```

Required: - `latitude` - `longitude`

Optional: - `timezone` --- defaults to `5.5`. - `date` --- defaults to
`LocalDate.now()`.

Example:

``` http
GET http://localhost:8080/api/v1/moon/daily?latitude=12.9716&longitude=77.5946&timezone=5.5
```

### Upcoming Moon phases

``` http
GET /api/v1/moon/phases
```

Optional: - `date` --- starting date. - `count` --- defaults to `8`;
accepted range is 1--99.

Example:

``` http
GET http://localhost:8080/api/v1/moon/phases?count=8
```

### Input validation

  Input             Accepted range
  ----------------- ----------------
  Latitude          -90 to 90
  Longitude         -180 to 180
  Timezone offset   -12 to 14
  Phase count       1 to 99

The daily endpoint requires latitude and longitude. Calling it without
them is an invalid request.

## 8. Spring Security

Moon read endpoints are public. The following matcher is configured
before the catch-all deny rule:

``` java
.requestMatchers(HttpMethod.GET, "/api/v1/moon/**").permitAll()
```

Matcher order matters: the public Moon GET rule must be evaluated before
`.anyRequest().denyAll()`.

No Authorization header is required for these GET endpoints.

## 9. Issues Encountered and Resolved

### Issue 1 --- Jackson 2 / Jackson 3 mismatch

**Symptom:** A `JsonNode` construction/deserialization error occurred
because the code imported:

``` java
com.fasterxml.jackson.databind.JsonNode
```

The project uses Spring Framework 7 / Spring Boot 4 with Jackson 3.

**Fix:** Use this import in both `UsnoMoonClient` and `MoonService`:

``` java
import tools.jackson.databind.JsonNode;
```

### Issue 2 --- Illumination returned as a percentage string

**Symptom:** The service attempted to convert `"31%"` using
`asDouble()`, which failed.

**Fix:** Read the value as text, remove `%`, trim whitespace and parse
with `Double.parseDouble()`.

### Issue 3 --- 403 Forbidden

**Symptom:** Spring Security blocked the Moon GET request.

**Cause:** The Moon routes were not included in the public request
matchers.

**Fix:** Add the public GET matcher before the catch-all deny rule:

``` java
.requestMatchers(HttpMethod.GET, "/api/v1/moon/**").permitAll()
```

## 10. Focused Postman Smoke Checks

  --------------------------------------------------------------------------------------------------------------------------
  Check                   Request                                                                    Expected result
  ----------------------- -------------------------------------------------------------------------- -----------------------
  Daily Moon data         `GET /api/v1/moon/daily?latitude=12.9716&longitude=77.5946&timezone=5.5`   Successful daily
                                                                                                     response

  Upcoming phases         `GET /api/v1/moon/phases?count=8`                                          Successful response
                                                                                                     containing phase events

  Missing coordinates     `GET /api/v1/moon/daily`                                                   Client error because
                                                                                                     required parameters are
                                                                                                     missing

  Invalid latitude        Daily request with latitude outside -90 to 90                              Validation error

  Invalid phase count     Phases request with count outside 1--99                                    Validation error

  Public access           Call both GET endpoints without Authorization                              No authentication
                                                                                                     required
  --------------------------------------------------------------------------------------------------------------------------

The developer confirmed the phases endpoint worked after the Jackson 3
correction and the daily endpoint worked after fixing illumination
parsing. The remaining rows are recommended checks, not claims of
completed execution.

## 11. Technical Learnings

1.  **Jackson version matters.** In this Spring Boot 4 / Spring
    Framework 7 project, use `tools.jackson.databind.JsonNode`, not the
    Jackson 2 package.
2.  **Inspect external API formats.** Numeric-looking values may arrive
    as formatted strings such as `"31%"`.
3.  **Separate responsibilities.** The client handles HTTP
    communication; the service handles parsing and mapping; the
    controller handles HTTP inputs and validation.
4.  **Configure finite timeouts.** External calls should not wait
    indefinitely.
5.  **Translate provider failures.** External API errors should be
    represented through application-level HTTP responses.
6.  **Order security matchers correctly.** Specific public route rules
    must precede broad deny rules.
7.  **Use application-owned DTOs.** Avoid coupling the public API
    directly to the provider's complete JSON response.

## 12. Sprint Outcome

Moon Explorer now exposes two read-only endpoints: - Daily Moon
information. - Upcoming lunar phase events.

The developer confirmed both endpoints working after resolving the
Jackson package mismatch and illumination parsing issue. The module
follows the existing layered architecture and exposes public GET routes.

**Sprint 12 status: Functionally working locally.**

These notes do not claim that the changes have been pushed or that every
suggested validation case has been executed.
