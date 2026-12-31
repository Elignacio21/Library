# Library Management System

REST API for managing a library: books, authors, users and loans, secured
with JWT authentication.

**Stack:** Java 21 · Spring Boot 3.5.3 · Spring Data JPA (Hibernate) ·
Spring Security + JWT (JJWT 0.12.6) · Jakarta Validation · MySQL 8 · Lombok ·
JUnit 5 + Mockito · Maven (wrapper included)

## What the application does

- **Authentication:** users log in and receive a JWT. Protected endpoints
  require that token (stateless sessions).
- **Books and authors:** full CRUD. Every book belongs to one author and has a
  genre from a fixed catalog (the `Genre` enum) and a stock of copies.
- **Users:** registered with a username, a unique email address and a password
  (stored as a BCrypt hash). The email is used to log in. A user can be
  penalized, which prevents borrowing books.
- **Loans:** a user borrows copies of a book. The loan decreases the available
  copies and returning it gives them back. Several loans can be created, or
  returned, in a single request.
- **Penalties:** a scheduled job penalizes users with overdue loans every day
  and lifts expired penalties. Penalties can also be applied manually.

All data is stored in MySQL: it survives restarting the server.

## Getting started

Requirements: JDK 21, Docker with the Compose plugin, Git, `curl` and `jq`. You
do not need to install MySQL or Maven: the project includes the Maven wrapper
(`mvnw`).

```bash
git clone <repository-url>
cd my-Library-In-Spring

# 1. Create your local environment file (Compose reads it automatically)
cp .env.example .env

# 2. (Optional) Set ADMIN_USERNAME, ADMIN_EMAIL and ADMIN_PASSWORD in .env
#    if you want an administrator created at application startup.

# 3. Start MySQL 8 and wait for its healthcheck
docker compose up -d --wait

# 4. Load the same variables for the application and start it
set -a
. ./.env
set +a
./mvnw spring-boot:run
```

The example credentials and JWT secret are for local development only. Replace
them before using the application outside your machine; never commit `.env` or
real credentials. The MySQL data is kept in a Docker volume across restarts.
Compose starts only MySQL; the application runs in the foreground through
Maven. If you set all three `ADMIN_*` values, restart the application so
`DataInitializer` can create the administrator. The application listens on
`http://localhost:8081`.

Run the following to stop MySQL while keeping its data volume:

```bash
docker compose down
```

On Windows (PowerShell), set the corresponding `$env:DB_USER`, `$env:DB_PASS`
and `$env:JWT_SECRET` values from `.env`, then run `mvnw.cmd spring-boot:run`.

Flyway applies the database migrations when the application starts.

### Administrator account

The application does **not** ship with any default administrator or password.
`DataInitializer` creates one on startup **only if all three** of these
environment variables are defined:

| Variable         | Description                              |
|------------------|------------------------------------------|
| `ADMIN_USERNAME` | Name of the administrator                |
| `ADMIN_EMAIL`    | Email of the administrator (used to log in) |
| `ADMIN_PASSWORD` | Password of the administrator (stored as a BCrypt hash) |

- If any of them is missing or blank, the application starts normally without
  creating an administrator and logs an info message.
- If a user with that name already exists, nothing is changed.
- The administrator receives the authorities `ROLE_ADMIN` and `ROLE_USER`.

Use a long, unique password and never commit it to Git.

Verify that it works by logging in (see [Authentication](#authentication)):
the runnable example below logs in and extracts the token automatically.

> **Upgrading from an older version:** previous versions created an
> administrator with a fixed, publicly known password. That password is still
> in the Git history, so on any instance that was already deployed you must
> change it (for example with `PATCH /users/{id}`) or delete that account.

> **Token lifetime property renamed:** `spring.app.timeDuring` is now
> `app.jwt.expiration-ms` and defaults to 1 hour instead of about 14 days.
> The old name is ignored (no error is raised), so update any deployment that
> still overrides `SPRING_APP_TIMEDURING`.

### Build and run the packaged JAR

```bash
./mvnw clean package            # runs the tests and builds the JAR
java -jar target/my-Library-In-Spring-0.0.1-SNAPSHOT.jar
```

## Configuration

Defined in `src/main/resources/application.properties`. Any property can be
overridden with an environment variable (Spring relaxed binding), so secrets
never need to be written in the file.
**Never commit real credentials or secrets to Git.**

| Environment variable / property | Description | Default |
|---------------------------------|-------------|---------|
| `DB_USER` | MySQL user (**required** by the app and Compose) | none |
| `DB_PASS` | MySQL password (**required** by the app and Compose) | none |
| `JWT_SECRET` | Base64-encoded JWT signing secret (**required**, at least 32 bytes after decoding) | none |
| `ADMIN_USERNAME` | Optional administrator username; set all three `ADMIN_*` variables to create the account | empty (no administrator) |
| `ADMIN_EMAIL` | Optional administrator email; this is the login identifier | empty |
| `ADMIN_PASSWORD` | Optional administrator password | empty |
| `APP_JWT_EXPIRATIONMS` | JWT lifetime in milliseconds (`long`) | `3600000` (1 hour) |
| `MYSQL_DATABASE` | Database created by Docker Compose | `library` |
| `MYSQL_ROOT_PASSWORD` | MySQL root password used by Docker Compose (**required**) | none |
| `SPRING_DATASOURCE_URL` | JDBC URL for the application | `jdbc:mysql://localhost:3306/library?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `SERVER_PORT` | HTTP port | `8081` |
| `SPRING_PROFILES_ACTIVE` | Spring profile; use `dev` to expose Swagger UI and OpenAPI publicly | none |

SQL statements are not logged by default. To enable them locally, activate the
`dev` profile with `SPRING_PROFILES_ACTIVE=dev`.

The three `ADMIN_*` variables are mapped in `application.properties`:

```properties
app.admin.username=${ADMIN_USERNAME:}
app.admin.email=${ADMIN_EMAIL:}
app.admin.password=${ADMIN_PASSWORD:}
```

The token lifetime is configured by `app.jwt.expiration-ms` (value in
milliseconds). Spring Boot's environment-variable form removes the hyphen, so
use `APP_JWT_EXPIRATIONMS` (not `APP_JWT_EXPIRATION_MS`):

```properties
# 1 hour; override with APP_JWT_EXPIRATIONMS in the environment.
app.jwt.expiration-ms=3600000
```

Set the JWT secret through the `JWT_SECRET` environment variable to a random
Base64-encoded value of at least 32 bytes:

```bash
export JWT_SECRET=$(openssl rand -base64 64)
```

## Authentication

Protected business endpoints require a JWT in the `Authorization` header.
`POST /signing` and `POST /users` (registration) are public. Swagger UI is
public only with the `dev` profile; otherwise, the documentation paths require
a valid JWT.

**Login:** `POST /signing`

```json
{
  "email": "<admin-email>",
  "password": "<admin-password>"
}
```

Response:

```json
{
  "username": "<admin-email>",
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "roles": ["ROLE_ADMIN", "ROLE_USER"]
}
```

> Login accepts the user's unique **email** as its single identifier. When
> registering with `POST /users`, provide both a display `username` and the
> real `email`; the server does not generate an email address.

Send the token on every request:

```bash
Authorization: Bearer <your-jwt-token>
```

Passwords are stored as BCrypt hashes. Tokens are signed with the configured
secret and expire after `app.jwt.expiration-ms` milliseconds (**1 hour** by
default). Once a token expires the API answers `401` and the client must log in
again with `POST /signing`.

**Authorization:** `ROLE_USER` and `ROLE_ADMIN` are enforced per endpoint.
Authenticated users can read the book and author catalogs; only administrators
can create, update or delete books and authors. Users can read and update their
own profile and manage their own loans; administrators can manage other users'
profiles and loans. User lists, penalties and account deletion are administrator
operations. The table below lists the required role for every API route.

## Try the API by hand

With the server running and an administrator created (see
[Administrator account](#administrator-account)), open another terminal in the
repository root. The example uses `jq` to parse responses and generates unique
names, so it does not depend on database IDs or a clean database:

```bash
set -euo pipefail
set -a
. ./.env
set +a
: "${ADMIN_USERNAME:?Set ADMIN_USERNAME in .env}"
: "${ADMIN_EMAIL:?Set ADMIN_EMAIL in .env}"
: "${ADMIN_PASSWORD:?Set ADMIN_PASSWORD in .env}"

BASE_URL=http://localhost:8081
RUN_ID="$(date +%s)-$$"
DEMO_USERNAME="reader-${RUN_ID}"
DEMO_EMAIL="${DEMO_USERNAME}@example.test"
DEMO_PASSWORD='reader-password-123'

ADMIN_LOGIN=$(curl -fsS -X POST "$BASE_URL/signing" \
  -H 'Content-Type: application/json' \
  --data "$(jq -nc --arg email "$ADMIN_EMAIL" --arg password "$ADMIN_PASSWORD" \
    '{email: $email, password: $password}')")
ADMIN_TOKEN=$(jq -er '.token' <<<"$ADMIN_LOGIN")

AUTHOR=$(curl -fsS -X POST "$BASE_URL/authors" \
  -H "Authorization: Bearer $ADMIN_TOKEN" -H 'Content-Type: application/json' \
  --data "$(jq -nc --arg name "API demo author ${RUN_ID}" \
    '{name: $name, nationality: "Colombian", biography: "Created from the README curl example"}')")
AUTHOR_ID=$(jq -er '.id' <<<"$AUTHOR")

BOOK=$(curl -fsS -X POST "$BASE_URL/books" \
  -H "Authorization: Bearer $ADMIN_TOKEN" -H 'Content-Type: application/json' \
  --data "$(jq -nc --arg title "API demo book ${RUN_ID}" --argjson authorId "$AUTHOR_ID" \
    '{title: $title, authorId: $authorId, genre: "FICTION", stock: 10, yearOfPublication: 2020, editorial: "Demo Press"}')")
BOOK_ID=$(jq -er '.id' <<<"$BOOK")

USER=$(curl -fsS -X POST "$BASE_URL/users" \
  -H 'Content-Type: application/json' \
  --data "$(jq -nc --arg username "$DEMO_USERNAME" --arg email "$DEMO_EMAIL" --arg password "$DEMO_PASSWORD" \
    '{username: $username, email: $email, password: $password}')")
USER_ID=$(jq -er '.id' <<<"$USER")

USER_LOGIN=$(curl -fsS -X POST "$BASE_URL/signing" \
  -H 'Content-Type: application/json' \
  --data "$(jq -nc --arg email "$DEMO_EMAIL" --arg password "$DEMO_PASSWORD" \
    '{email: $email, password: $password}')")
USER_TOKEN=$(jq -er '.token' <<<"$USER_LOGIN")

# The loan is created for the authenticated user; LoanRequest has no idUser field.
LOAN=$(curl -fsS -X POST "$BASE_URL/loans" \
  -H "Authorization: Bearer $USER_TOKEN" -H 'Content-Type: application/json' \
  --data "$(jq -nc --argjson bookId "$BOOK_ID" '{bookId: $bookId, stock: 2}')")
LOAN_ID=$(jq -er '.id' <<<"$LOAN")

curl -fsS "$BASE_URL/books/$BOOK_ID" -H "Authorization: Bearer $USER_TOKEN" | jq .
curl -fsS "$BASE_URL/loans/getLoansByUserId/$USER_ID" \
  -H "Authorization: Bearer $USER_TOKEN" | jq .
curl -fsS -X PATCH "$BASE_URL/loans/$LOAN_ID" \
  -H "Authorization: Bearer $USER_TOKEN" | jq .
```

## Endpoints

Request and response bodies use JSON unless noted otherwise. The base URL is
`http://localhost:8081` (there is no `/api` prefix). `POST /signing` and
`POST /users` are public; every other business endpoint requires
`Authorization: Bearer <token>`. Swagger UI and OpenAPI are public only with
the `dev` profile.

Roles below use `USER` and `ADMIN` as shorthand for the authorities
`ROLE_USER` and `ROLE_ADMIN`. “Owner” means the authenticated account associated
with the requested user or loan.

### Authentication

| Method | Path | Required role | Description |
|--------|------|---------------|-------------|
| POST | `/signing` | Public | Log in with `email` and `password`; returns a JWT and roles. |

### Books

| Method | Path | Required role | Description |
|--------|------|---------------|-------------|
| GET | `/books` | USER or ADMIN | List all books. |
| GET | `/books/{id}` | USER or ADMIN | Get a book by ID. |
| GET | `/books/name/{name}` | USER or ADMIN | Find books by title. |
| GET | `/books/isAvailable` | USER or ADMIN | List books with available copies. |
| GET | `/books/isNotAvailable` | USER or ADMIN | List books without available copies. |
| GET | `/books/genre/{genre}` | USER or ADMIN | List books of a [genre](#genres). |
| POST | `/books` | ADMIN | Create a book; body: `title`, `authorId`, `genre`, `stock`, `yearOfPublication`, `editorial` (`201`). |
| PUT | `/books/{id}` | ADMIN | Replace book details; body: `title`, `authorId`, `genre`, `yearOfPublication`, `editorial`. |
| PUT | `/books/name/{name}` | ADMIN | Replace book details by title; `409` if the title matches multiple books. |
| PATCH | `/books/{id}` | ADMIN | Partially update `title`, `genre`, `yearOfPublication` and/or `editorial`. |
| PATCH | `/books/name/{name}` | ADMIN | Partially update by title; `409` if the title matches multiple books. |
| DELETE | `/books/{id}` | ADMIN | Delete a book (`204`); `409` if it has loan records. |

**Breaking change:** book requests and responses now use `genre`, and the genre
filter is `/books/genre/{genre}`. The former `gender` JSON field and
`/books/gender/{gender}` route are no longer supported; update clients when
upgrading to this major version.

Notes:

- `stock` sets both the total and the available copies of the new book.
- In requests and responses, `genre` is the name of the genre as text (for example
  `"FANTASY"`), and an unknown field is rejected. To change the author, use `PUT`.
- Deleting a book with loan history returns `409 Conflict` and a descriptive
  message, whether the loan is still active or has been returned.

Example PATCH body:

```json
{ "title": "1984", "genre": "FICTION", "yearOfPublication": 1949 }
```

### Authors

| Method | Path | Required role | Description |
|--------|------|---------------|-------------|
| GET | `/authors` | USER or ADMIN | List all authors. |
| GET | `/authors/{id}` | USER or ADMIN | Get an author by ID. |
| GET | `/authors/name/{name}` | USER or ADMIN | Get an author by name. |
| POST | `/authors` | ADMIN | Create an author; body: `name`, `nationality`, `biography` (`201`). |
| PUT | `/authors/{id}` | ADMIN | Replace author details; same body as `POST`. |
| PUT | `/authors/name/{name}` | ADMIN | Replace an author selected by name. |
| PATCH | `/authors/{id}` | ADMIN | Partially update `name`, `nationality` and/or `biography`. |
| PATCH | `/authors/name/{name}` | ADMIN | Partially update an author selected by name. |
| DELETE | `/authors/{id}` | ADMIN | Delete an author (`204`); `409` if the author has books. |

Deleting an author with associated books returns `409 Conflict` with a
descriptive message.

### Users

| Method | Path | Required role | Description |
|--------|------|---------------|-------------|
| GET | `/users` | ADMIN | List all users. |
| GET | `/users/{id}` | Owner or ADMIN | Get your own user, or any user as an administrator. |
| GET | `/users/isPenalized` | ADMIN | List penalized users. |
| GET | `/users/isNotPenalized` | ADMIN | List users who are not penalized. |
| POST | `/users` | Public | Register with `username`, `email`, `password` (`201`). |
| PUT | `/users/{id}` | Owner or ADMIN | Replace user details; body: `username`, `email`, `password`. |
| PATCH | `/users/{id}` | Owner or ADMIN | Update `username` and/or `password`. |
| PATCH | `/users/penalize/{id}` | ADMIN | Penalize a user for 30 days. |
| DELETE | `/users/{id}` | ADMIN | Delete a user (`204`); `409` if the user has loans. |

Registration requires a non-blank `username`, a non-blank valid `email`, and a
non-blank `password` of at least five characters. Both usernames and email
addresses must be unique; a duplicate returns `409 Conflict`.

```json
{
  "username": "leo",
  "email": "leo@example.com",
  "password": "secret123"
}
```

User responses never include the password:

```json
{
  "id": 2,
  "username": "leo",
  "roles": ["ROLE_USER"],
  "penalized": false,
  "penalityDate": null
}
```

### Loans

| Method | Path | Required role | Description |
|--------|------|---------------|-------------|
| POST | `/loans` | USER or ADMIN | Borrow for the authenticated account; body: `bookId`, `stock` (`201`). |
| POST | `/loans/multipleLoan` | USER or ADMIN | Borrow multiple books for the authenticated account; body: `bookIds` array (`201`). |
| PATCH | `/loans/{id}` | Owner or ADMIN | Return one of your loans, or any loan as an administrator. |
| PATCH | `/loans/returnMultipleLoans` | Owner or ADMIN | Return loans; body is an array of loan IDs. Non-admin users can return only their own. |
| GET | `/loans/{id}` | Owner or ADMIN | Get one of your loans, or any loan as an administrator. |
| GET | `/loans/getLoansByUserId/{id}` | Owner or ADMIN | List your loans, or another user's loans as an administrator. |

Create several loans:

```json
{
  "bookIds": [
    { "bookId": 1, "stock": 2 },
    { "bookId": 3, "stock": 1 }
  ]
}
```

`POST /loans` accepts only `bookId` and `stock`; the loan owner comes from the
JWT, not a request field. Return several loans with `PATCH
/loans/returnMultipleLoans`; its body is the array itself, not an object:

```json
[8, 9]
```

## Errors

Errors use a common JSON format:

```json
{
  "code": 404,
  "type": "NOT_FOUND",
  "message": "Book with id: 99 not found",
  "path": "/books/99",
  "time": "2026-11-29T10:15:30.123456",
  "details": null
}
```

Validation errors (`400`) add a `details` list with one entry per invalid
field:

```json
{
  "code": 400,
  "type": "BAD_REQUEST",
  "message": "Validation failed for argument ...",
  "path": "/books",
  "time": "2026-11-29T10:15:30.123456",
  "details": [
    { "field": "title", "errorCode": "NotBlank", "message": "must not be blank" }
  ]
}
```

A missing, invalid or expired token (`401`) uses the same format:

```json
{
  "code": 401,
  "type": "UNAUTHORIZED",
  "message": "Missing, invalid or expired token",
  "path": "/books",
  "time": "2026-12-21T10:15:30.123456",
  "details": null
}
```

| Status | When |
|--------|------|
| `200` | Successful reads, login, updates, loan returns and penalty operations. Empty user and loan lists are returned as `200` with `[]`. |
| `201` | A book, author, user or loan was created. |
| `204` | Successful deletion. The response has no body. |
| `400` | Invalid request body/field, malformed JSON, unknown genre, invalid loan quantity, insufficient stock or an attempt to return an already-returned loan. Validation responses may include `details`. |
| `401` | Missing, invalid or expired JWT, or invalid login credentials. |
| `403` | The role or account owner is not allowed to perform the operation, or a penalized user tries to borrow. |
| `404` | The requested resource does not exist. Empty `/authors`, `/books/name/{name}`, `/books/isAvailable`, `/books/isNotAvailable` and `/books/genre/{genre}` results also return `404`; other empty collection endpoints return `200` with `[]`. |
| `409` | Duplicate username/email, an ambiguous title lookup, a concurrent book update, or deleting a book, author or user that is still referenced. Delete conflicts include a descriptive message. |
| `500` | Unexpected server error; the response hides internal exception details. |

## Business rules

- **Authors:** `name`, `nationality` and `biography` are required.
- **Books:** `title` and `editorial` are required, `authorId` must belong to an
  existing author, `yearOfPublication` and `stock` must be positive, and
  `genre` must be one of the genres below.
- **Users:** `username` and a valid, unique `email` are required, and the
  password must have at least 5 characters. Login uses `email`. New users
  receive the `ROLE_USER` authority.
- **Loans:**
  - the quantity must be 1 or more and cannot exceed the available copies;
  - creating a loan subtracts the copies from the book, returning it adds them
    back, and a loan cannot be returned twice;
  - the return date is 10 days after the loan date;
  - a penalized user cannot borrow books;
  - when several loans are created in one request, they are all created or none
    is (one transaction).
- **Penalties:**
  - every day at midnight a scheduled job (`PenaltyService.checkPenalties`)
    penalizes users with overdue loans that were not returned, and lifts the
    penalties whose date has expired;
  - an administrator can penalize a user manually for 30 days with
    `PATCH /users/penalize/{id}`.
- **Referenced deletes:** deleting a book with loan history, an author with
  books, or a user with loans returns `409 Conflict` with a descriptive message.

### Genres

`FICTION`, `NON_FICTION`, `MYSTERY`, `FANTASY`, `SCIENCE_FICTION`,
`BIOGRAPHY`, `HISTORY`, `ROMANCE`, `THRILLER`, `EPIC_FANTASY`,
`MAGICAL_REALISM`, `SELF_HELP` (the `Genre` enum is the source of truth).

## Data model

```
Author 1 ──── * Book 1 ──── * Loan * ──── 1 User
```

Tables: `author`, `book`, `loan`, `user` and `user_roles` (the roles of each
user). A book keeps its `totalCopies` and its `availableCopies`; a loan stores
how many copies were borrowed (`stock`), the loan and return dates and whether
it was returned. Flyway migration `V3` renames the book column from `gender` to
`genre` while preserving existing values.

## Tests

```bash
./mvnw test                                   # whole suite
./mvnw test -Dtest=BookServiceTest            # one class
./mvnw test -Dtest=BookServiceTest#putBookById  # one test
./mvnw test -Dtest=DataInitializerTest        # administrator creation, with and without the ADMIN_* variables
./mvnw test -Dtest=JwtUtilsTest               # token lifetime: expired tokens are rejected, exp - iat matches the configuration
./mvnw test-compile                           # compile only, lists all errors
```

The service tests (`BookServiceTest`, `AuthorServiceTest`, `DataInitializerTest`)
use Mockito and need neither Spring nor a database. `JwtUtilsTest` builds
`JwtUtils` by hand (no Mockito) and needs neither the Spring context nor a
database.
`MyLibraryInSpringApplicationTests` starts the whole application, so it needs
MySQL running and the `DB_USER` and `DB_PASS` variables set.

## Documentation

- [Swagger UI](http://localhost:8081/swagger-ui/index.html): available when the
  `dev` profile is active. Start the app with
  `SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run`, log in through
  `POST /signing`, then enter the returned JWT in **Authorize** (without the
  `Bearer ` prefix) to call protected endpoints.
- Javadoc is generated in CI and uploaded as the `javadoc` artifact. Download
  it from the latest successful GitHub Actions run to browse `index.html`.

## Project structure

```
src/main/java/com/github/Ignacio/my_Library_In_Spring/
├── MyLibraryInSpringApplication.java   # Entry point (enables scheduling)
├── Controllers/        # REST endpoints (Auth, Book, Author, User, Loan)
├── Service/            # Business logic (+ interfaces/, DataInitializer, PenaltyService)
├── Repository/         # Spring Data JPA repositories
├── Entity/             # JPA entities: Author, Book, Loan, User
├── DTOs/               # Request/response objects, Mapper and the Genre enum
├── Security/           # Spring Security config, JWT filter and utilities
└── HandlingError/      # GlobalExceptionHandler, custom exceptions, ApiError
src/main/resources/application.properties
src/test/               # JUnit 5 + Mockito tests
```

Controllers only translate HTTP to service calls, services hold the business
rules and are the only layer that uses the repositories, and every error goes
through `GlobalExceptionHandler`.

## Known limitations and roadmap

- **No refresh tokens:** tokens last 1 hour by default and cannot be renewed;
  the client has to log in again when one expires.
- **Availability lists:** `/books/isAvailable` and `/books/isNotAvailable` may
  not reflect the current stock. Use the `availableCopies` and `available`
  fields of the book instead.
- **Planned:** pagination and sorting.