# UniqueVerse -- APOD Persistence & Latest APOD

## Overview

This implementation extends the initial NASA Astronomy Picture of the
Day (APOD) integration with PostgreSQL persistence, date-based
retrieval, latest-published retrieval, and fallback to cached data when
NASA is unavailable.

Architecture:
`Controller → Service → NASA Client / Repository → PostgreSQL`

## What was implemented

### 1. NASA APOD client

The NASA client uses the updated APOD endpoint:

`https://science.nasa.gov/wp-json/wp/v2/apod-basic`

Supported retrieval paths:

-   Latest published APOD: `GET /wp-json/wp/v2/apod-basic`
-   APOD for a specific date: `GET /wp-json/wp/v2/apod-basic/{YYMMDD}`

The requested `LocalDate` is formatted as `YYMMDD` before making a
date-specific request. The client uses connection and read timeouts.

### 2. APOD persistence

The `ApodEntry` JPA entity represents a cached APOD record.

The `apod_entries` table stores:

  Column          Purpose
  --------------- ---------------------------------------------
  `date`          APOD publication date and primary key
  `title`         APOD title
  `explanation`   Description of the astronomy image or media
  `media_type`    Media type, such as image or video
  `url`           NASA-provided media/article URL
  `hdurl`         Optional high-resolution media URL
  `copyright`     Optional copyright information

The publication date is the primary key because there should be one APOD
record per date.

### 3. Repository

`ApodRepository` extends `JpaRepository<ApodEntry, LocalDate>`.

It provides: - Lookup by publication date using `findById(date)`. -
Latest cached entry using `findTopByOrderByDateDesc()`.

### 4. Service behaviour

The service coordinates NASA requests and database caching.

#### Latest published APOD

`getLatestApod()`:

1.  Requests the latest published APOD from NASA.
2.  Reads the publication date returned by NASA.
3.  Checks whether that date is already cached.
4.  Returns the cached entry when present.
5.  Otherwise maps the NASA response to `ApodEntry`, saves it, and
    returns the response.
6.  If NASA is unavailable, returns the most recent cached entry when
    one exists.
7.  If no cached entry exists, returns HTTP 503.

This avoids assuming that NASA publishes a new APOD at midnight in the
application's local timezone.

#### APOD for a specific date

`getApod(date)`:

1.  Checks PostgreSQL for the requested date.
2.  Returns the cached record when found.
3.  On a cache miss, requests that date from NASA.
4.  Maps and saves the response.
5.  If NASA fails, attempts to return the most recent cached entry.
6.  If no cached entry exists, returns HTTP 503.

A requested date that NASA has not published yet can return HTTP 404
from NASA. The service's fallback behaviour then applies.

### 5. Controller endpoints

Base path: `/api/v1/apod`

  --------------------------------------------------------------------------------
  Method                  Endpoint                         Behaviour
  ----------------------- -------------------------------- -----------------------
  GET                     `/api/v1/apod/today`             Returns the latest
                                                           published APOD

  GET                     `/api/v1/apod?date=YYYY-MM-DD`   Returns APOD for the
                                                           requested date

  GET                     `/api/v1/apod`                   Returns APOD for the
                                                           current date through
                                                           the date-based service
                                                           path, if the controller
                                                           retains the optional
                                                           date parameter
  --------------------------------------------------------------------------------

The `/today` endpoint uses NASA's latest-published endpoint. It does not
assume that the latest APOD date equals the server's local calendar
date.

## Database migrations

The APOD table was introduced through Flyway migration
`V8__create_apod_entries_table.sql`.

The title and copyright columns were subsequently expanded to support
longer NASA content through `V9__expand_apod_text_columns.sql`. The V9
migration changes those columns to PostgreSQL `TEXT`.

Existing migrations should remain unchanged. Flyway applies V8 and V9 in
sequence.

## API response and data mapping

The existing `ApodResponse` DTO remains the API response model.

The service maps between `ApodResponse` and `ApodEntry`: - NASA response
→ entity before persistence. - Entity → response when serving cached
data.

Optional fields such as `hdurl` and `copyright` may be absent. The
`media_type` field is mapped from NASA's JSON property to the Java
`mediaType` field.

## Error handling and fallback

-   NASA success: return the response and persist it when not already
    cached.
-   NASA failure with cached data available: return the most recent
    cached APOD.
-   NASA failure without cached data: return HTTP 503.
-   Requested APOD date not published by NASA: NASA may return HTTP 404;
    the service then follows its fallback path.

Temporary debugging output such as `System.out.println()` and
`printStackTrace()` should be removed before committing.

## Manual verification performed

The implementation was manually verified through Postman and application
logs.

Verification covered: 1. Latest published APOD endpoint. 2. Historical
APOD lookup using a date. 3. Successful persistence of NASA data to
PostgreSQL. 4. Repeated request returning the cached record. 5. Fallback
behaviour when NASA does not provide the requested entry or is
unavailable. 6. Application restart with persisted APOD data still
available.

A successful database insert confirmed that the NASA response could be
mapped and stored. A repeated request confirmed that the database cache
path was used.

## Important implementation notes

-   NASA's latest published APOD date may differ from the application's
    local calendar date.
-   Use the latest-published endpoint for `/today`.
-   Keep the date-specific endpoint for historical APOD requests.
-   Do not expose JPA entities directly from controllers.
-   Keep NASA API/network concerns inside `NasaApodClient`.
-   Keep orchestration and fallback logic inside `ApodService`.
-   Keep database access inside `ApodRepository`.
-   Do not edit previously applied Flyway migrations. Add a new
    migration for schema changes.

## Completion status

**APOD persistence and latest-published retrieval implementation:
completed and manually verified locally.**

Before pushing, remove temporary debugging statements, review the
changed files, and commit the implementation.
