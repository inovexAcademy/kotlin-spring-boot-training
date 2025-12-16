# Service Layer - Kotlin Spring Boot Training

Learn Spring Data R2DBC with reactive repositories and Flow transformations.

## 🎯 Learning Objectives

- Spring Data R2DBC with `CoroutineCrudRepository`
- Query derivation from method names
- Custom queries with `@Query` annotation
- Extension functions for DTO mapping
- Flow transformations

## 🚀 Getting Started

```bash
# Run tests (will fail initially due to TODO() placeholders)
./gradlew test

# Run the application
./gradlew bootRun
```

The application runs on `http://localhost:8080` with an H2 in-memory database.

---

## 📝 Exercises Overview

| Exercise | Topic                  | Test Command                                     |
| -------- | ---------------------- | ------------------------------------------------ |
| 2.1a-f   | Service Implementation | `./gradlew test --tests "*TaskIntegrationTest*"` |

---

## Reference: Study Before Starting

### Repository Pattern

**File:** `src/main/kotlin/de/inovex/servicelayer/repository/TaskRepository.kt`

Study how `CoroutineCrudRepository` provides:

- Automatic CRUD methods (`save`, `findById`, `deleteById`, etc.)
- Query derivation from method names (`findByGroupId`)
- Custom queries with `@Query` annotation

### DTO Extension Functions

**File:** `src/main/kotlin/de/inovex/servicelayer/dto/TaskDtos.kt`

Study the extension function pattern:

- `Task.toResponse()` - Entity to DTO
- `CreateTaskRequest.toEntity()` - DTO to Entity

---

## Exercise 2.1: Service Implementation

**File:** `src/main/kotlin/de/inovex/servicelayer/service/TaskService.kt`

Implement service methods using the R2DBC repositories.

### 2.1a: `create()`

Create a new task with optional group validation.

**Key Concepts:**

- `require()` for validation
- Extension function `toEntity()`
- Repository `save()` method

```bash
./gradlew test --tests "*POST*"
```

### 2.1b: `findAll()`

Return tasks with optional group filter.

**Key Concepts:**

- Conditional repository method selection
- `Flow.map {}` for transformations

```bash
./gradlew test --tests "*GET api tasks should*"
```

### 2.1c: `findById()`

Find task by ID with null handling.

**Key Concepts:**

- Repository returns nullable
- Safe call chain `?.`

```bash
./gradlew test --tests "*GET api tasks id*"
```

### 2.1d: `update()`

Update with partial data using `copy()`.

**Key Concepts:**

- Elvis operator for defaults
- Updating timestamps
- Tag conversion with `Task.tagsToString()`

```bash
./gradlew test --tests "*PUT*"
```

### 2.1e: `delete()`

Delete with existence check.

**Key Concepts:**

- `existsById()` before delete
- Return boolean success

```bash
./gradlew test --tests "*DELETE*"
```

### 2.1f: `search()`

Use custom query for text search.

**Key Concepts:**

- Custom `@Query` method from repository
- Flow transformation

```bash
./gradlew test --tests "*search*"
```

---

## ✅ Full Verification

```bash
./gradlew test
```

**Expected:** All task and group integration tests passing

---

## 📁 Solutions

Solutions are in: `src/main/kotlin/de/inovex/servicelayer/solutions/ServiceLayerSolutions.kt`

**⚠️ Try to complete the exercises before looking at solutions!**
