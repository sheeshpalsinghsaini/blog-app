# AGENTS.md — Blog App Codebase Guide

## Architecture Overview

Spring Boot 4.1.0 REST API (Java 21) backed by PostgreSQL. Standard layered structure:

```
Controller → Service (interface) → Repository (JPA) → PostgreSQL
```

**Key packages** under `com.intelligence.learning`:
- `controller/` — REST endpoints (`ArticleController`, `CategoryController`)
- `services/` — service interfaces; `services/impl/` — concrete implementations
- `entity/` — JPA entities mapped to `first_app` schema in PostgreSQL
- `model/dto/` — request/response DTOs (Lombok `@Builder`)
- `model/enums/` — `Status` enum used on `ArticleEntity`
- `exception/` — `GlobalExceptionHandler`, `ResourceNotFoundException`, `ApiResponse` record
- `repository/` — Spring Data JPA repositories

## Dual Service Implementation Pattern

`ArticleService` has **two implementations** — this is intentional:

| Class | Annotation | Purpose |
|---|---|---|
| `ArticleServiceDBImpl` | `@Primary` | **Active** — reads from PostgreSQL via `ArticleRepository` |
| `ArticleServiceImpl` | `@Service` | In-memory (ArrayList) — kept as a reference/dev fallback |

`@Primary` on `ArticleServiceDBImpl` makes it the injected bean. To swap to in-memory, remove `@Primary` or add `@Primary` to `ArticleServiceImpl`. **New service implementations must follow this same interface-first pattern.**

## Entity Relationships

- `ArticleEntity` (`article_table`, schema `first_app`) — `@ManyToOne` → `CategoryEntity`, `@ManyToOne` → `UserEntity`
- `CategoryEntity` (`category_table`, schema `first_app`) — `@OneToMany(cascade = ALL, orphanRemoval = true)` → `ArticleEntity`
- Note: entity field is `paid` (Boolean), but DTO field is `isPaid` — manually reconciled in mapping.

## DTO Mapping

**MapStruct 1.6.3 is configured but not yet used.** Current mapping is done manually via Lombok builders in `ArticleServiceDBImpl.getAll()`. When adding new service methods, either continue manual mapping or introduce a MapStruct `@Mapper` interface under `model/dto/`.

## Exception Handling

Throw `ResourceNotFoundException` (not raw `RuntimeException`) to trigger the `GlobalExceptionHandler`, which returns a structured `ApiResponse` record with HTTP 404. The in-memory `ArticleServiceImpl` still uses raw `RuntimeException` — fix when porting logic to `ArticleServiceDBImpl`.

## API URL Conventions

Base path: `/api/v1/`

- Collection: `POST /api/v1/articles`, `GET /api/v1/articles`
- Single resource: `GET /api/v1/{articleId}`, `PUT /api/v1/{articleId}`, `DELETE /api/v1/{articleId}`

> ⚠️ The single-resource paths are missing the `/articles/` segment — likely a bug to fix.

## Developer Workflows

**Build & run:**
```bash
./mvnw spring-boot:run
./mvnw clean package
```

**Database setup:** PostgreSQL must be running locally on port 5432. Create the database and schema before first run:
```sql
CREATE DATABASE blog_app;
CREATE SCHEMA first_app;
```
Set the DB password in `src/main/resources/application.yaml` (currently blank). DDL is `update` — Hibernate auto-creates/alters tables.

**Annotation processors:** Both Lombok and MapStruct are wired as `annotationProcessorPaths` in `maven-compiler-plugin`. Always run a full Maven compile (`./mvnw compile`) after adding new MapStruct mappers or Lombok-annotated classes.

## What Is Incomplete / In Progress

- `CategoryController` — stub only, no endpoints yet
- `CategoryService` interface exists with no implementation
- `ArticleServiceDBImpl` — only `getAll()` is implemented; other methods return `null`/`""`
- `config/` package is empty — likely for future security/bean config
- `UserEntity` exists but has no repository or service layer

