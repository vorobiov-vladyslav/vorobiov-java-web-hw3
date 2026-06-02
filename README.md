# Homework #3 — Flyway migrations + CRUD

A Java application that uses **Flyway** to manage an H2 database schema through
versioned migrations, and a `ClientService` that performs CRUD operations over
the `client` entity via JDBC.

## Requirements

- Java 21+
- Gradle 8+ (a Gradle wrapper is included — use `./gradlew`)
- H2 Database 2.2.224 and Flyway 10 (pulled in automatically)

## Project layout

```
.
├── build.gradle
├── settings.gradle
├── src/main/resources/db/migration/
│   ├── V1__init_db.sql            — schema (tables: worker, client, project, project_worker)
│   └── V2__populate_db.sql        — seed data
├── src/main/java/com/homework/
│   ├── Main.java                  — runs Flyway migrations on startup
│   ├── Database.java              — Singleton wrapping a JDBC Connection
│   ├── ClientService.java         — CRUD operations for the client entity
│   ├── ClientNotFoundException.java — thrown when a client id does not exist
│   └── model/Client.java          — client model
└── src/test/java/com/homework/
    └── ClientServiceTest.java     — JUnit 5 tests for ClientService (H2 in-memory)
```

Data is stored in `./data/homework.mv.db` (H2 file mode).

## Running

```bash
./gradlew run
```

On startup Flyway connects to the database and applies any pending migrations
(`V1__init_db.sql`, `V2__populate_db.sql`). The migration log is printed to the
console. Subsequent runs report `No migration necessary` because Flyway tracks
applied versions in the `flyway_schema_history` table.

## Testing

```bash
./gradlew test
```

`ClientServiceTest` covers every CRUD method, the validation rules, and the
exception cases. Each test runs against a fresh H2 in-memory database created
and migrated by Flyway, so the tests never touch the `./data` file database.

## `ClientService` API

| Method | Description |
|---|---|
| `long create(String name)` | Adds a client, returns the generated id |
| `String getById(long id)` | Returns the client's name |
| `void setName(long id, String name)` | Renames a client |
| `void deleteById(long id)` | Deletes a client |
| `List<Client> listAll()` | Returns all clients |

Input is validated: `name` must be non-null and 2–1000 characters (matching the
DB `CHECK` constraint); `id` must be positive. Missing clients raise
`ClientNotFoundException`.

## What is used

- **Flyway** — versioned, repeatable database migrations
- **Singleton** — `Database`, via the initialization-on-demand holder idiom
- **PreparedStatement** + `RETURN_GENERATED_KEYS` — for all CRUD queries
- **try-with-resources** — for `PreparedStatement` and `ResultSet`
- **JUnit 5** — unit tests for `ClientService` on an H2 in-memory database
