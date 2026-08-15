# LEARNING.md — Blog App: Detailed Project Documentation

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Tech Stack](#2-tech-stack)
3. [Project Structure](#3-project-structure)
4. [Layered Architecture — How It Works](#4-layered-architecture--how-it-works)
5. [JPA Entities](#5-jpa-entities)
6. [DTOs (Data Transfer Objects)](#6-dtos-data-transfer-objects)
7. [Repository Layer](#7-repository-layer)
8. [Service Layer](#8-service-layer)
9. [Controller Layer](#9-controller-layer)
10. [MapStruct — DTO Mapping](#10-mapstruct--dto-mapping)
11. [Exception Handling](#11-exception-handling)
12. [Lombok Annotations Explained](#12-lombok-annotations-explained)
13. [Key Design Patterns Used](#13-key-design-patterns-used)
14. [API Reference](#14-api-reference)
15. [Database Setup](#15-database-setup)
16. [What's Incomplete & What to Build Next](#16-whats-incomplete--what-to-build-next)

---

## 1. Project Overview

This is a **Blog Application REST API** built with Spring Boot. It allows you to manage blog articles and categories. The app is connected to a PostgreSQL database and follows standard enterprise Java conventions.

**Core capabilities (current):**
- Full CRUD operations for Articles (Create, Read, Update, Delete)
- Category entity defined (endpoints not yet implemented)
- Structured exception handling with custom error responses
- MapStruct-based DTO ↔ Entity mapping

---

## 2. Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Programming language |
| Spring Boot | 4.1.0 | Application framework |
| Spring Data JPA | (Boot-managed) | ORM / database access |
| Hibernate | (Boot-managed) | JPA implementation |
| PostgreSQL | Latest | Relational database |
| Lombok | Latest | Boilerplate code reduction |
| MapStruct | 1.6.3 | DTO ↔ Entity mapping (compile-time) |
| Maven | Wrapper included | Build tool |

---

## 3. Project Structure

```
com.intelligence.learning/
├── BlogAppApplication.java            ← App entry point (@SpringBootApplication)
├── config/                            ← Empty — reserved for security/bean config
├── controller/
│   ├── ArticleController.java         ← REST endpoints for articles
│   └── CategoryController.java        ← Stub — no endpoints yet
├── entity/
│   ├── ArticleEntity.java             ← Maps to article_table (schema: first_app)
│   ├── CategoryEntity.java            ← Maps to category_table (schema: first_app)
│   └── UserEntity.java                ← Entity only — no repo/service yet
├── exception/
│   ├── ApiResponse.java               ← Structured error response (Java record)
│   ├── GlobalExceptionHandler.java    ← Centralized exception handling
│   └── ResourceNotFoundException.java ← Custom 404 exception
├── mapper/
│   └── ArticleMapper.java             ← MapStruct interface for Article mapping
├── model/
│   ├── dto/
│   │   └── ArticleDto.java            ← Data Transfer Object for Article
│   └── enums/
│       └── Status.java                ← Enum: e.g. DRAFT, PUBLISHED
├── repository/
│   └── ArticleRepository.java         ← Spring Data JPA repository
└── services/
    ├── ArticleService.java            ← Service interface (contract)
    ├── CategoryService.java           ← Interface only — no implementation yet
    └── impl/
        ├── ArticleServiceDBImpl.java  ← @Primary — Active DB implementation
        └── ArticleServiceImpl.java    ← In-memory fallback (ArrayList)
```

---

## 4. Layered Architecture — How It Works

```
HTTP Request
     ↓
[Controller]          ← Receives request, delegates to service
     ↓
[Service Interface]   ← Defines the contract (what to do)
     ↓
[Service Impl]        ← Contains business logic (how to do it)
     ↓
[Repository]          ← Talks to the database via Spring Data JPA
     ↓
[PostgreSQL DB]       ← Stores data in first_app schema
```

**Why use interfaces for services?**
- Decouples consumers (controllers) from implementations
- Allows swapping implementations without changing the controller
- Makes unit testing easier — you can mock the interface
- Follows the Dependency Inversion Principle (SOLID)

---

## 5. JPA Entities

Entities are Java classes that map directly to database tables using `@Entity`.

### ArticleEntity

```java
@Entity
@Table(name = "article_table", schema = "first_app")
public class ArticleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long articleId;          // Primary key, auto-incremented

    private String title;
    
    @Column(name = "short_desc")
    private String shortDescription;

    @Lob
    private String content;          // Large text content (blog body)

    private Boolean paid;            // ⚠️ DTO calls this isPaid
    
    @Enumerated(EnumType.STRING)
    private Status status;           // Stored as string in DB (e.g., "PUBLISHED")

    private LocalDateTime publishedDate;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private Double rating;
    private Double price;
    private Double readingMinutes;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private CategoryEntity category; // FK → category_table

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;         // FK → user_table
}
```

**Key annotation breakdown:**

| Annotation | Meaning |
|---|---|
| `@Entity` | Marks this class as a database table |
| `@Table(name, schema)` | Specifies exact table name and schema |
| `@Id` | Marks the primary key field |
| `@GeneratedValue(IDENTITY)` | Auto-increment ID from the database |
| `@Column(name = "short_desc")` | Maps field to a differently named DB column |
| `@Lob` | For large text fields (stored as TEXT/CLOB) |
| `@Enumerated(STRING)` | Saves enum as its string name, not ordinal |
| `@ManyToOne` | Many articles belong to one category/user |
| `@JoinColumn(name)` | Specifies the foreign key column name |

### CategoryEntity

```java
@Entity
@Table(name = "category_table", schema = "first_app")
public class CategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categoryId;
    private String name;
    private String description;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ArticleEntity> articles = new ArrayList<>();
}
```

**Relationship explained:**
- One Category → Many Articles (`@OneToMany`)
- `cascade = ALL` → any DB operation on Category cascades to its Articles
- `orphanRemoval = true` → removing an article from the list deletes it from DB
- `mappedBy = "category"` → the `ArticleEntity.category` field owns the FK

### Entity Relationship Diagram

```
CategoryEntity  (1) ──────────────── (Many)  ArticleEntity
                                                    │
UserEntity      (1) ──────────────── (Many)  ArticleEntity
```

---

## 6. DTOs (Data Transfer Objects)

DTOs are what the API sends and receives — they shield the internal entity structure from external clients.

### ArticleDto

```java
@Getter @Setter @Builder
@AllArgsConstructor @NoArgsConstructor
public class ArticleDto {
    private Long articleId;
    private String title;
    private String shortDescription;
    private String content;
    private Boolean isPaid;         // ⚠️ Entity has 'paid', DTO has 'isPaid'
    private Status status;
    private LocalDateTime publishedDate;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private Double rating;
    private Double price;
    private Double readingMinutes;
}
```

**Why use DTOs?**
- Hides internal DB fields (e.g., foreign key IDs, internal audit fields)
- Controls exactly what data enters/leaves the API
- Prevents accidental exposure of sensitive or relational data
- Allows the API shape to evolve independently from the DB schema

**`paid` vs `isPaid` — the field name mismatch:**
- `ArticleEntity` has: `private Boolean paid`
- `ArticleDto` has: `private Boolean isPaid`
- MapStruct reconciles this with explicit `@Mapping(source = "paid", target = "isPaid")`

---

## 7. Repository Layer

```java
public interface ArticleRepository extends JpaRepository<ArticleEntity, Long> {
    // No custom queries needed — Spring Data provides everything
}
```

By extending `JpaRepository<EntityType, IdType>`, you get these methods **for free**:

| Method | Description |
|---|---|
| `findAll()` | Returns all records |
| `findById(id)` | Returns `Optional<T>` for a given ID |
| `save(entity)` | Insert or update (upsert) |
| `delete(entity)` | Delete a specific entity |
| `deleteById(id)` | Delete by primary key |
| `count()` | Count all records |
| `existsById(id)` | Check if record exists |

No SQL is needed! Spring Data JPA auto-generates queries from method names.

---

## 8. Service Layer

### The Interface (Contract)

```java
public interface ArticleService {
    List<ArticleDto> getAll();
    ArticleDto getArticleById(Long articleId);
    ArticleDto createArticle(ArticleDto articleDto);
    ArticleDto updateArticle(ArticleDto articleDto, Long articleId);
    String deleteArticle(Long articleId);
}
```

### Dual Implementation Pattern

Two classes implement `ArticleService`:

| Class | Annotation | Active? | Storage |
|---|---|---|---|
| `ArticleServiceDBImpl` | `@Primary` | ✅ Yes | PostgreSQL via JPA |
| `ArticleServiceImpl` | `@Service` | ❌ No (overridden by @Primary) | In-memory ArrayList |

`@Primary` tells Spring: *"When multiple beans satisfy the same interface, inject this one."*

To swap to in-memory: remove `@Primary` from `ArticleServiceDBImpl` (or add it to `ArticleServiceImpl`).

### ArticleServiceDBImpl — Method Walkthrough

**`getAll()`** — Fetch all articles
```java
return articleRepository.findAll()
        .stream()
        .map(articleMapper::toDTO)   // each entity → DTO via MapStruct
        .toList();
```

**`getArticleById()`** — Find one article
```java
return Optional.ofNullable(articleId)
        .flatMap(articleRepository::findById)   // DB lookup
        .map(articleMapper::toDTO)              // entity → DTO
        .orElseThrow(() -> new ResourceNotFoundException("Resource Not Found"));
```

**`createArticle()`** — Save new article
```java
return Optional.ofNullable(articleDto)
        .map(articleMapper::toEntity)       // DTO → Entity
        .map(articleRepository::save)       // persist to DB
        .map(articleMapper::toDTO)          // Entity → DTO (with generated ID)
        .orElseThrow(() -> new RuntimeException("Failed to create article"));
```

**`updateArticle()`** — Update existing article
```java
return Optional.ofNullable(articleId)
        .flatMap(articleRepository::findById)                           // find existing
        .map(entity -> articleMapper.updateEntityFromDto(dto, entity))  // merge fields
        .map(articleRepository::save)                                   // persist
        .map(articleMapper::toDTO)
        .orElseThrow(() -> new ResourceNotFoundException("Resource Not Found"));
```

**`deleteArticle()`** — Delete an article
```java
return Optional.ofNullable(articleId)
        .flatMap(articleRepository::findById)
        .map(entity -> {
            articleRepository.delete(entity);
            return "Article deleted successfully. ID: " + articleId;
        })
        .orElseThrow(() -> new ResourceNotFoundException("Resource Not Found"));
```

---

## 9. Controller Layer

```java
@RestController
@RequestMapping("/api/v1/")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;  // injected via constructor

    @PostMapping("/articles")
    public ResponseEntity<ArticleDto> createArticle(@RequestBody ArticleDto articleDto) {
        return new ResponseEntity<>(articleService.createArticle(articleDto), HttpStatus.CREATED);
    }

    @GetMapping("/articles")
    public ResponseEntity<List<ArticleDto>> getAll() {
        return new ResponseEntity<>(articleService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/{articleId}")
    public ResponseEntity<ArticleDto> getArticleById(@PathVariable Long articleId) {
        return new ResponseEntity<>(articleService.getArticleById(articleId), HttpStatus.OK);
    }

    @PutMapping("/{articleId}")
    public ResponseEntity<ArticleDto> updateArticle(
            @PathVariable Long articleId,
            @RequestBody ArticleDto articleDto) {
        return new ResponseEntity<>(articleService.updateArticle(articleDto, articleId), HttpStatus.OK);
    }

    @DeleteMapping("/{articleId}")
    public ResponseEntity<String> deleteArticle(@PathVariable Long articleId) {
        return new ResponseEntity<>(articleService.deleteArticle(articleId), HttpStatus.OK);
    }
}
```

**Annotation breakdown:**

| Annotation | Purpose |
|---|---|
| `@RestController` | Combines `@Controller` + `@ResponseBody` — returns JSON automatically |
| `@RequestMapping("/api/v1/")` | Base URL prefix for all endpoints in this class |
| `@RequiredArgsConstructor` | Lombok generates constructor for `final` fields (constructor injection) |
| `@PostMapping`, `@GetMapping`, etc. | Maps HTTP method + path to a handler method |
| `@RequestBody` | Deserializes incoming JSON into a Java object |
| `@PathVariable` | Extracts a value from the URL path (e.g., `/5` → `articleId = 5`) |
| `ResponseEntity<T>` | Wraps the response body with an HTTP status code |

> ⚠️ **Known Bug:** Single-resource endpoints use `/{articleId}` instead of `/articles/{articleId}`.  
> This means `GET /api/v1/5` works but `GET /api/v1/articles/5` does not — to fix, update path to `/articles/{articleId}`.

---

## 10. MapStruct — DTO Mapping

MapStruct **generates** mapping code at **compile time**. You write only the interface; the implementation is auto-generated into `target/generated-sources/`.

```java
@Mapper(componentModel = "spring")  // registers mapper as a Spring bean
public interface ArticleMapper {

    // Entity → DTO: maps 'paid' field to 'isPaid'
    @Mapping(source = "paid", target = "isPaid")
    ArticleDto toDTO(ArticleEntity entity);

    // DTO → Entity: maps 'isPaid' field to 'paid'
    @Mapping(source = "isPaid", target = "paid")
    ArticleEntity toEntity(ArticleDto dto);

    // For updates: merge DTO into existing entity
    @Mapping(source = "isPaid", target = "paid")
    @Mapping(target = "articleId", ignore = true)   // never overwrite PK
    @Mapping(target = "category", ignore = true)    // don't touch relationships
    @Mapping(target = "user", ignore = true)
    ArticleEntity updateEntityFromDto(ArticleDto dto, @MappingTarget ArticleEntity entity);
}
```

The generated `ArticleMapperImpl.java` can be found at:
```
target/generated-sources/annotations/com/intelligence/learning/mapper/ArticleMapperImpl.java
```

**Why MapStruct over manual mapping?**

| | MapStruct | Manual |
|---|---|---|
| Boilerplate | None | High |
| Type safety | Compile-time | Runtime |
| Performance | Direct method calls | Same |
| Maintainability | Add one @Mapping | Update every setter |

---

## 11. Exception Handling

### The Complete Flow

```
Service throws ResourceNotFoundException("Resource Not Found")
              ↓
@RestControllerAdvice catches it (GlobalExceptionHandler)
              ↓
Returns structured ApiResponse JSON with HTTP 404
```

### ResourceNotFoundException

```java
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

Extends `RuntimeException` — no need to declare `throws` in method signatures.

### ApiResponse — Java Record

```java
public record ApiResponse(String message, int statusCode, String status) {
    public static ApiResponse create(String message, int statusCode, String status) {
        return new ApiResponse(message, statusCode, status);
    }
}
```

A **Java Record** (Java 16+) auto-generates:
- Compact constructor
- Getters (field name = method name, e.g., `response.message()`)
- `equals()`, `hashCode()`, `toString()`

Records are **immutable** — perfect for response objects.

### GlobalExceptionHandler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> handleException(Exception ex) {
        return new ResponseEntity<>(
            ApiResponse.create(ex.getMessage(), 404, "NOT_FOUND"),
            HttpStatus.NOT_FOUND
        );
    }
}
```

**Sample error JSON response:**
```json
{
  "message": "Resource Not Found",
  "statusCode": 404,
  "status": "NOT_FOUND"
}
```

---

## 12. Lombok Annotations Explained

| Annotation | What it generates |
|---|---|
| `@Getter` | `getX()` for every field |
| `@Setter` | `setX(value)` for every field |
| `@Builder` | Builder pattern: `ArticleDto.builder().title("x").build()` |
| `@AllArgsConstructor` | Constructor with all fields as parameters |
| `@NoArgsConstructor` | Empty default constructor (required by JPA/Jackson) |
| `@RequiredArgsConstructor` | Constructor for all `final` fields (used for DI) |

**Why constructor injection with `@RequiredArgsConstructor`?**

```java
// With Lombok @RequiredArgsConstructor — clean and recommended
@RequiredArgsConstructor
public class ArticleController {
    private final ArticleService articleService;  // injected via constructor
}

// Without Lombok — verbose, same result
public class ArticleController {
    private final ArticleService articleService;
    
    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }
}
```

Constructor injection is preferred over `@Autowired` field injection because:
- Dependencies are explicit and immutable (`final`)
- Easier to unit test (can pass mock in constructor)
- Spring recommends it

---

## 13. Key Design Patterns Used

### 1. Interface-First Service Pattern
Define behavior in an interface (`ArticleService`), implement separately. The controller depends on the **interface**, never the concrete class.

### 2. DTO Pattern
Never expose entities directly to API clients. Always convert to/from DTOs at the service boundary.

### 3. Optional Chaining (Functional Style)
```java
Optional.ofNullable(id)
    .flatMap(repo::findById)
    .map(mapper::toDTO)
    .orElseThrow(ResourceNotFoundException::new)
```
Avoids null checks and `NullPointerException`. Each step only runs if the previous produced a value.

### 4. @Primary for Bean Selection
When two beans implement the same interface, `@Primary` tells Spring which to inject — no changes needed in the consumer (controller).

### 5. Global Exception Handling
`@RestControllerAdvice` centralizes all error handling. Services simply `throw`, and the handler converts it to a clean JSON response.

---

## 14. API Reference

### Base URL: `http://localhost:8080/api/v1`

| Method | Endpoint | Description | Request Body | HTTP Status |
|---|---|---|---|---|
| `POST` | `/articles` | Create a new article | `ArticleDto` JSON | 201 Created |
| `GET` | `/articles` | Get all articles | — | 200 OK |
| `GET` | `/{articleId}` | Get article by ID | — | 200 OK / 404 |
| `PUT` | `/{articleId}` | Update an article | `ArticleDto` JSON | 200 OK / 404 |
| `DELETE` | `/{articleId}` | Delete an article | — | 200 OK / 404 |

### Sample Request Body (POST `/articles`)

```json
{
  "title": "Getting Started with Spring Boot",
  "shortDescription": "A beginner-friendly guide to Spring Boot REST APIs",
  "content": "Spring Boot simplifies the setup of production-ready applications...",
  "isPaid": false,
  "status": "PUBLISHED",
  "publishedDate": "2026-08-14T10:00:00",
  "rating": 4.8,
  "price": 0.0,
  "readingMinutes": 12.0
}
```

### Sample Success Response

```json
{
  "articleId": 1,
  "title": "Getting Started with Spring Boot",
  "shortDescription": "A beginner-friendly guide to Spring Boot REST APIs",
  "content": "Spring Boot simplifies...",
  "isPaid": false,
  "status": "PUBLISHED",
  "publishedDate": "2026-08-14T10:00:00",
  "rating": 4.8,
  "price": 0.0,
  "readingMinutes": 12.0
}
```

### Sample Error Response (404)

```json
{
  "message": "Resource Not Found",
  "statusCode": 404,
  "status": "NOT_FOUND"
}
```

---

## 15. Database Setup

### Step 1 — Create database and schema

```sql
CREATE DATABASE blog_app;

-- Connect to blog_app first, then:
CREATE SCHEMA first_app;
```

### Step 2 — Configure `application.yaml`

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/blog_app
    username: postgres
    password: YOUR_PASSWORD_HERE    # ← fill this in
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update              # auto-creates/alters tables on startup
    show-sql: true                  # logs SQL queries (useful for learning)
    properties:
      hibernate:
        default_schema: first_app
        format_sql: true
```

### DDL Auto Options Explained

| Value | Behaviour | When to use |
|---|---|---|
| `create` | Drops and recreates all tables on startup | Fresh start only |
| `create-drop` | Creates on start, drops on stop | Tests |
| `update` | Alters tables to match entities | Development ✅ |
| `validate` | Checks schema matches, fails if not | Staging/Prod |
| `none` | Does nothing | Production ✅ |

### Step 3 — Build & Run

```bash
# Run the application
./mvnw spring-boot:run

# Build a JAR
./mvnw clean package

# Compile only (required after adding MapStruct mappers or Lombok classes)
./mvnw compile
```

> **Note:** Always run `./mvnw compile` after adding new MapStruct `@Mapper` interfaces or new Lombok-annotated classes. The annotation processors must regenerate the implementation files.

---

## 16. What's Incomplete & What to Build Next

### Current Gaps

| Area | Current State | What's Needed |
|---|---|---|
| `CategoryController` | Stub — no endpoints | Implement CRUD endpoints |
| `CategoryService` | Interface only | Create `CategoryServiceDBImpl` with `@Primary` |
| `CategoryRepository` | Missing entirely | Create `extends JpaRepository<CategoryEntity, Long>` |
| `UserEntity` | Entity only | Add `UserRepository`, `UserService`, `UserController` |
| Single-resource URL bug | `/{articleId}` missing `/articles/` | Fix to `/articles/{articleId}` |
| `createArticle` exception | Uses `RuntimeException` | Replace with `ResourceNotFoundException` or custom exception |
| `config/` package | Empty | Add security config, CORS, beans as needed |

### Suggested Next Exercise: Implement `CategoryService`

Follow this step-by-step to practice the full pattern:

**1.** Create `CategoryDto` in `model/dto/`
```java
@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
public class CategoryDto {
    private Long categoryId;
    private String name;
    private String description;
}
```

**2.** Create `CategoryRepository` in `repository/`
```java
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {}
```

**3.** Add methods to `CategoryService` interface
```java
public interface CategoryService {
    List<CategoryDto> getAll();
    CategoryDto getCategoryById(Long id);
    CategoryDto createCategory(CategoryDto dto);
    CategoryDto updateCategory(CategoryDto dto, Long id);
    String deleteCategory(Long id);
}
```

**4.** Create `CategoryMapper` in `mapper/`
```java
@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryDto toDTO(CategoryEntity entity);
    CategoryEntity toEntity(CategoryDto dto);
}
```

**5.** Create `CategoryServiceDBImpl` in `services/impl/`
```java
@Service
@Primary
@RequiredArgsConstructor
public class CategoryServiceDBImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    // implement all methods...
}
```

**6.** Add endpoints to `CategoryController`
```java
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    // add @GetMapping, @PostMapping, etc.
}
```

---

*Happy coding and learning! 🚀*

