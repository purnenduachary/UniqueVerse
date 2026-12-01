# UniqueVerse - Sprint 7 Notes

## Docker Containerization & Local Container Orchestration

------------------------------------------------------------------------

## 1. Sprint Objective

Sprint 7 moves UniqueVerse from a host-only development setup to a
containerized runtime.

### Goals

-   Package the Spring Boot application as a Docker image.
-   Run Spring Boot and PostgreSQL as separate containers.
-   Connect the containers through Docker Compose networking.
-   Externalize runtime configuration with environment variables.
-   Persist PostgreSQL data with a Docker volume.
-   Verify the complete stack manually.
-   Establish the foundation for later deployment.

### Target architecture

``` text
                    Docker Compose
                         │
              ┌──────────┴──────────┐
              │                     │
              ▼                     ▼
      ┌────────────────┐    ┌────────────────┐
      │ uniqueverse-app│    │ uniqueverse-   │
      │ Spring Boot    │───▶│ postgres       │
      │ Port 8080      │    │ PostgreSQL 17  │
      └────────────────┘    └───────┬────────┘
                                    │
                                    ▼
                         uniqueverse-postgres-data
```

------------------------------------------------------------------------

## 2. Why Docker?

Without Docker, the developer machine needs to provide:

``` text
Java
Maven
PostgreSQL
Environment variables
```

With Docker Compose:

``` text
docker compose up
```

starts the application environment as a reproducible set of services.

Docker does not replace the application's architecture. It packages and
runs that architecture.

------------------------------------------------------------------------

# 3. Dockerfile

## File

``` text
Dockerfile
```

## Current implementation

``` dockerfile
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/uniqueverse-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

## Line-by-line

### `FROM`

``` dockerfile
FROM eclipse-temurin:21-jre
```

Uses a Java 21 JRE runtime image.

The project targets Java 21, and the final container only needs to run
the already-built JAR.

### `WORKDIR`

``` dockerfile
WORKDIR /app
```

Sets `/app` as the working directory inside the image.

### `COPY`

``` dockerfile
COPY target/uniqueverse-0.0.1-SNAPSHOT.jar app.jar
```

Copies the Maven-built JAR into the image.

The container does not need the source code or Maven to run the packaged
application.

### `EXPOSE`

``` dockerfile
EXPOSE 8080
```

Documents that the application listens on port 8080.

It does not publish the port by itself.

### `ENTRYPOINT`

``` dockerfile
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Defines the process started when the container runs.

------------------------------------------------------------------------

# 4. Maven → Docker Flow

The application was first packaged with:

``` powershell
.\mvnw.cmd clean package -DskipTests
```

This produces:

``` text
target/uniqueverse-0.0.1-SNAPSHOT.jar
```

Then Docker builds the runtime image:

``` powershell
docker build -t uniqueverse:local .
```

The complete flow is:

``` text
Java source
    ↓
Maven
    ↓
JAR
    ↓
Dockerfile
    ↓
Docker image
    ↓
Docker container
```

Docker is running the packaged application. Maven performs the Java
build.

------------------------------------------------------------------------

# 5. Docker Compose

Compose manages the two services:

``` text
postgres
uniqueverse
```

Conceptually:

``` yaml
services:
  postgres:
    image: postgres:17

  uniqueverse:
    build:
      context: .
      dockerfile: Dockerfile
```

Compose also manages:

-   networking
-   environment variables
-   port mappings
-   persistent volumes
-   service startup order

------------------------------------------------------------------------

# 6. PostgreSQL Container

The database service uses PostgreSQL 17:

``` yaml
postgres:
  image: postgres:17
  container_name: uniqueverse-postgres
  restart: unless-stopped
```

Database configuration:

``` yaml
environment:
  POSTGRES_DB: uniqueVerse
  POSTGRES_USER: postgres
  POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
```

The password is supplied at runtime instead of being hardcoded into
source control.

------------------------------------------------------------------------

# 7. PostgreSQL Persistent Volume

The database uses:

``` yaml
volumes:
  - uniqueverse-postgres-data:/var/lib/postgresql/data
```

This creates persistent storage.

Important distinction:

``` text
Container → disposable runtime
Volume    → persistent data
```

Recreating the PostgreSQL container does not automatically recreate the
database.

------------------------------------------------------------------------

# 8. The PostgreSQL Password Problem

During Compose startup, the application initially failed with:

``` text
FATAL: password authentication failed for user "postgres"
```

The network was already working because the application could reach
PostgreSQL.

The real problem was the existing PostgreSQL volume.

PostgreSQL initialization variables such as:

``` text
POSTGRES_PASSWORD
```

are used when the database data directory is initialized.

If the volume already contains an initialized database, changing the
environment variable does not automatically change the stored PostgreSQL
password.

### Development fix

Because this was a disposable local development database:

``` powershell
docker compose down
docker volume rm uniqueverse_uniqueverse-postgres-data
docker compose up --build
```

This forced PostgreSQL to initialize a fresh database using the current
password.

### Important

Deleting a database volume is destructive.

Only do this when the data is disposable or backed up.

------------------------------------------------------------------------

# 9. Docker Networking

This is the most important networking lesson from Sprint 7.

When Spring Boot runs directly on the host:

``` text
jdbc:postgresql://localhost:5432/uniqueVerse
```

is correct.

When Spring Boot runs inside Docker Compose:

``` text
jdbc:postgresql://postgres:5432/uniqueVerse
```

is correct.

Why?

Inside the application container:

``` text
localhost
```

means:

``` text
the application container itself
```

It does not mean the PostgreSQL container.

Compose provides internal DNS using service names.

Therefore:

``` text
uniqueverse-app
      │
      │ postgres:5432
      ▼
uniqueverse-postgres
```

The service name:

``` text
postgres
```

is the database hostname.

------------------------------------------------------------------------

# 10. Host Port vs Container Port

The application uses:

``` yaml
ports:
  - "8080:8080"
```

Meaning:

``` text
Host       Container
8080   →   8080
```

Therefore Postman can call:

``` text
http://localhost:8080
```

The application itself still listens on container port 8080.

------------------------------------------------------------------------

# 11. PostgreSQL Host Port

The current development Compose configuration exposes:

``` yaml
ports:
  - "5432:5432"
```

This permits host-side tools to connect to PostgreSQL.

However, the Spring Boot container does not need this mapping.

It connects through the internal Compose network:

``` text
postgres:5432
```

A later production configuration should avoid exposing PostgreSQL
unnecessarily.

------------------------------------------------------------------------

# 12. Compose Network

Compose creates a shared network similar to:

``` text
uniqueverse_default
```

Both containers join it:

``` text
uniqueverse-app
       │
       │ internal network
       ▼
uniqueverse-postgres
```

The application can resolve:

``` text
postgres
```

through Docker's internal DNS.

------------------------------------------------------------------------

# 13. Application Environment

The application container receives configuration such as:

``` yaml
environment:
  DB_URL: jdbc:postgresql://postgres:5432/uniqueVerse
  DB_USERNAME: postgres
  DB_PASSWORD: ${POSTGRES_PASSWORD}

  JWT_SECRET: ${JWT_SECRET}

  ADMIN_USERNAME: ${ADMIN_USERNAME}
  ADMIN_EMAIL: ${ADMIN_EMAIL}
  ADMIN_PASSWORD: ${ADMIN_PASSWORD}

  NASA_API_KEY: ${NASA_API_KEY}
```

The image itself remains environment-independent.

This is important for moving the same image between environments.

------------------------------------------------------------------------

# 14. PowerShell Environment Setup

For local Compose execution:

``` powershell
$env:POSTGRES_PASSWORD="<your-postgres-password>"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_EMAIL="admin@uniqueverse.com"
$env:ADMIN_PASSWORD="<your-admin-password>"
$env:NASA_API_KEY="<your-nasa-api-key>"
$env:JWT_SECRET="<your-jwt-secret>"

docker compose up --build
```

Never commit real secret values into Git.

------------------------------------------------------------------------

# 15. IntelliJ Environment Variables

When launching Spring Boot directly from IntelliJ, environment variables
use:

``` text
NAME=value
```

Example:

``` text
ADMIN_USERNAME=admin
ADMIN_EMAIL=admin@uniqueverse.com
```

Do not use PowerShell syntax inside IntelliJ:

``` text
$env:ADMIN_USERNAME=admin
```

PowerShell syntax belongs in PowerShell.

------------------------------------------------------------------------

# 16. Docker Compose Startup

The full-stack command is:

``` powershell
docker compose up --build
```

The startup sequence is approximately:

``` text
Build application image
        ↓
Start PostgreSQL
        ↓
Create/use PostgreSQL volume
        ↓
Create Compose network
        ↓
Start Spring Boot container
        ↓
Flyway connects to PostgreSQL
        ↓
Hibernate initializes
        ↓
Admin seed executes
        ↓
Spring Boot starts
```

Successful startup produced:

``` text
Started UniqueVerseApplication in 10.36 seconds
```

and:

``` text
Initial ADMIN user created.
UniqueVerse is up and running!
```

This confirms the complete startup chain succeeded.

------------------------------------------------------------------------

# 17. `depends_on`

The application depends on PostgreSQL:

``` yaml
depends_on:
  - postgres
```

This controls startup ordering.

It does **not** inherently guarantee that PostgreSQL is ready to accept
connections.

For a more production-oriented Compose configuration, health checks can
be added and the application can depend on database health.

------------------------------------------------------------------------

# 18. Manual Verification

After startup, verify the application with Postman.

### Planets

``` http
GET http://localhost:8080/api/v1/planets
```

Expected:

``` text
200 OK
```

### NASA APOD

``` http
GET http://localhost:8080/api/v1/apod
```

Expected:

``` text
200 OK
```

The APOD endpoint should return the NASA response mapped through
UniqueVerse.

------------------------------------------------------------------------

# 19. Useful Docker Commands

### Running containers

``` powershell
docker ps
```

### All containers

``` powershell
docker ps -a
```

### Application logs

``` powershell
docker logs uniqueverse-app
```

### Follow application logs

``` powershell
docker logs -f uniqueverse-app
```

### PostgreSQL logs

``` powershell
docker logs uniqueverse-postgres
```

### Images

``` powershell
docker images
```

### Volumes

``` powershell
docker volume ls
```

### Networks

``` powershell
docker network ls
```

### Resolved Compose configuration

``` powershell
docker compose config
```

This is useful for detecting unresolved `${...}` variables.

### Stop the stack

``` powershell
docker compose down
```

This removes the containers/network while normally retaining named
volumes.

------------------------------------------------------------------------

# 20. Troubleshooting

## `password authentication failed`

``` text
FATAL: password authentication failed for user "postgres"
```

Likely cause:

``` text
Existing PostgreSQL volume
        ↓
Old database password
        ↓
New Compose password does not match
```

For disposable development data:

``` powershell
docker compose down
docker volume rm uniqueverse_uniqueverse-postgres-data
docker compose up --build
```

------------------------------------------------------------------------

## Container name conflict

Example:

``` text
Conflict. The container name "/uniqueverse-app" is already in use
```

Remove the stale manually created container:

``` powershell
docker rm -f uniqueverse-app
```

Then restart Compose.

------------------------------------------------------------------------

## Missing environment variable

Example:

``` text
The "NASA_API_KEY" variable is not set
```

Set it in the current PowerShell process and inspect:

``` powershell
docker compose config
```

There should be no unresolved-variable warnings.

------------------------------------------------------------------------

## Wrong database URL

Incorrect inside Docker:

``` text
jdbc:postgresql://localhost:5432/uniqueVerse
```

Correct:

``` text
jdbc:postgresql://postgres:5432/uniqueVerse
```

------------------------------------------------------------------------

# 21. Docker Image vs Container

### Image

A packaged, reusable template.

``` text
uniqueverse:local
```

### Container

A running instance of an image.

``` text
uniqueverse-app
```

Flow:

``` text
Dockerfile
    ↓
Image
    ↓
Container
```

------------------------------------------------------------------------

# 22. Dockerfile vs Docker Compose

### Dockerfile

Answers:

> How is the UniqueVerse image built?

It defines:

-   base runtime
-   working directory
-   application artifact
-   exposed application port
-   startup command

### Docker Compose

Answers:

> How do the application's containers run together?

It defines:

-   services
-   network
-   volumes
-   environment
-   port mappings
-   dependencies

Therefore:

``` text
Dockerfile → image construction
Compose    → multi-container runtime
```

------------------------------------------------------------------------

# 23. Why PostgreSQL Is Separate

Spring Boot and PostgreSQL are separate containers:

``` text
uniqueverse-app
uniqueverse-postgres
```

This is preferable to installing both into one container.

Benefits:

-   independent lifecycle
-   clear responsibility
-   easier replacement
-   cleaner networking
-   easier scaling
-   easier deployment

------------------------------------------------------------------------

# 24. Secrets

Never put real values into:

-   Dockerfile
-   Java source
-   public README
-   committed `compose.yaml`

Secrets include:

``` text
POSTGRES_PASSWORD
JWT_SECRET
ADMIN_PASSWORD
NASA_API_KEY
```

Use placeholders in documentation:

``` text
<your-postgres-password>
<your-jwt-secret>
<your-admin-password>
<your-nasa-api-key>
```

The credentials used during development should be rotated before public
release if they have been exposed.

------------------------------------------------------------------------

# 25. What Docker Does Not Solve

Dockerization alone does not provide:

-   HTTPS
-   production secret management
-   database backups
-   monitoring
-   centralized logging
-   production health checks
-   zero-downtime deployment
-   cloud networking
-   production PostgreSQL operations
-   horizontal scaling

Those belong to the deployment/release stage.

------------------------------------------------------------------------

# 26. Sprint 7 Interview Questions

### Q1. What is Docker?

Docker packages applications and their runtime dependencies into
portable containers.

### Q2. Image vs container?

``` text
Image     → packaged template
Container → running instance
```

### Q3. Why use a JRE image?

The application is already compiled into a JAR. The final runtime only
needs Java to execute it.

### Q4. What does `EXPOSE 8080` do?

It documents the container's listening port. Host publishing is
configured separately.

### Q5. Why does Dockerized Spring Boot use `postgres` instead of `localhost`?

Because `localhost` refers to the Spring Boot container. `postgres` is
the PostgreSQL Compose service hostname.

### Q6. What does `8080:8080` mean?

``` text
host port : container port
```

### Q7. What is a Docker volume?

Persistent storage independent of a container's lifecycle.

### Q8. Why did changing `POSTGRES_PASSWORD` not change the existing database password?

Because PostgreSQL had already initialized its data directory in the
persistent volume.

### Q9. What is the difference between Dockerfile and Compose?

``` text
Dockerfile → builds an image
Compose    → runs/configures multiple services
```

### Q10. Does `depends_on` guarantee PostgreSQL readiness?

No. It mainly controls startup ordering. Health checks are needed for
reliable readiness semantics.

### Q11. Why should secrets not be placed in Docker images?

Images can be inspected, copied, and distributed. Runtime configuration
keeps secrets outside the image.

### Q12. Why separate PostgreSQL and Spring Boot into different containers?

Each service has an independent responsibility and lifecycle.

------------------------------------------------------------------------

# 27. Sprint 7 Mental Model

Remember:

``` text
                    Maven
                      │
                      ▼
               Spring Boot JAR
                      │
                      ▼
                 Dockerfile
                      │
                      ▼
                Docker Image
                      │
                      ▼
             uniqueverse-app
                      │
                 postgres:5432
                      │
                      ▼
             uniqueverse-postgres
                      │
                      ▼
        uniqueverse-postgres-data
```

From a client:

``` text
Postman
   │
   ▼
localhost:8080
   │
   ▼
Docker port mapping
   │
   ▼
Spring Boot container
   │
   ├───────────────┐
   │               │
   ▼               ▼
PostgreSQL       NASA API
```

The core lesson is:

> Docker packages the application. Docker Compose packages the
> environment around the application.

------------------------------------------------------------------------

# 28. Sprint 7 Definition of Done

-   [x] Verify Java/Maven environment
-   [x] Build Spring Boot JAR
-   [x] Create Dockerfile
-   [x] Build Docker image
-   [x] Configure Spring Boot container
-   [x] Configure PostgreSQL container
-   [x] Configure persistent PostgreSQL volume
-   [x] Configure Compose network
-   [x] Configure runtime environment variables
-   [x] Configure container-to-container database URL
-   [x] Resolve PostgreSQL volume/password issue
-   [x] Start full stack successfully
-   [x] Verify Spring Boot startup
-   [ ] Verify `/api/v1/planets` from Postman
-   [ ] Verify `/api/v1/apod` from Postman
-   [ ] Commit Sprint 7 changes
-   [ ] Push Sprint 7 changes to GitHub

------------------------------------------------------------------------

## Final Takeaway

Sprint 7 establishes the containerized runtime foundation for
UniqueVerse.

The important architecture is:

``` text
Dockerfile
   ↓
UniqueVerse image
   ↓
uniqueverse-app container
   │
   ├── Spring Boot
   ├── Security
   ├── JPA/Flyway
   └── REST APIs
           │
           ▼
   Docker Compose network
           │
           ▼
uniqueverse-postgres
           │
           ▼
persistent volume
```

The most important practical lesson is that **container networking and
host networking are different**.

Host execution:

``` text
localhost:5432
```

Docker Compose execution:

``` text
postgres:5432
```

That distinction is what allowed the same UniqueVerse application to
move from host execution to a multi-container runtime without changing
its core application architecture.
