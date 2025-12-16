# Web Layer - Kotlin Spring Boot Training

Learn WebFlux functional endpoints with Kotlin coroutines using in-memory storage.

## 🎯 Learning Objectives

- Kotlin enum classes with properties
- Data classes with default values and computed properties
- Kotlinx Serialization with `@Serializable`
- WebFlux functional endpoints with `coRouter`
- Kotlin coroutines: `suspend` functions and `Flow`
- In-memory data storage with `ConcurrentHashMap`

## 🚀 Getting Started

```bash
# Run all tests (will fail initially due to TODO() placeholders)
./gradlew test

# Run the application
./gradlew bootRun
```

The application runs on `http://localhost:8080`

---

## 📝 Exercises Overview

| Exercise | Topic                  | Test Command                                     |
| -------- | ---------------------- | ------------------------------------------------ |
| 1.1      | TaskPriority enum      | `./gradlew test --tests "*TaskPriorityTest*"`    |
| 1.2      | TaskStatus enum        | `./gradlew test --tests "*TaskStatusTest*"`      |
| 1.3      | Task DTOs              | `./gradlew test --tests "*TaskDtosTest*"`        |
| 1.4      | Router Configuration   | `./gradlew test --tests "*TaskIntegrationTest*"` |
| 1.5a-f   | Service Implementation | `./gradlew test --tests "*TaskIntegrationTest*"` |

---

## Exercise 1.1: TaskPriority Enum

**File:** `src/main/kotlin/de/inovex/weblayer/task/model/TaskPriority.kt`

Create an enum class representing task priorities with `@Serializable`.

**Requirements:**

- Define four priority levels: LOW, MEDIUM, HIGH, CRITICAL
- Each has a `weight` property for sorting (1-4)
- Use `@Serializable` annotation for JSON serialization

**Key Concepts:**

- Enum constructor parameters
- `@Serializable` annotation from kotlinx-serialization
- Kotlinx-serialization automatically handles enum names

**Verify:**

```bash
./gradlew test --tests "*TaskPriorityTest*"
```

---

## Exercise 1.2: TaskStatus Enum

**File:** `src/main/kotlin/de/inovex/weblayer/task/model/TaskStatus.kt`

Create an enum with multiple properties.

**Requirements:**

- Five statuses: TODO, IN_PROGRESS, BLOCKED, DONE, CANCELLED
- `displayName`: Human-readable text (e.g., "To Do", "In Progress")
- `isTerminal`: True for completed states (DONE, CANCELLED)
- Use `@Serializable` annotation

**Verify:**

```bash
./gradlew test --tests "*TaskStatusTest*"
```

---

## Exercise 1.3: Task DTOs

**File:** `src/main/kotlin/de/inovex/weblayer/task/dto/TaskDtos.kt`

**Note:** Requires 1.1 and 1.2 to be completed first!

Implement computed properties in `TaskResponse`:

- `isOverdue`: True if past due date and not finished
- `isCompleted`: True if status is DONE

**Key Concepts:**

- Computed properties with custom getters
- Safe call operator `?.` with `let {}`
- Elvis operator `?:` for defaults

**Verify:**

```bash
./gradlew test --tests "*TaskDtosTest*"
```

---

## Exercise 1.4: Router Configuration

**File:** `src/main/kotlin/de/inovex/weblayer/config/RouterConfiguration.kt`

Define HTTP routes using the `coRouter` DSL.

**Required Endpoints:**

- `GET /api/tasks` - List all tasks
- `GET /api/tasks/search` - Search tasks
- `GET /api/tasks/{id}` - Get by ID
- `POST /api/tasks` - Create
- `PUT /api/tasks/{id}` - Update
- `DELETE /api/tasks/{id}` - Delete

**Key Concepts:**

- `coRouter {}` DSL for coroutine routing
- `.nest {}` for grouping routes
- Method references: `handler::methodName`
- Route order matters!

**Verify:**

```bash
./gradlew test --tests "*TaskIntegrationTest*"
```

(Tests will still fail until 1.5 is complete)

---

## Exercise 1.5: In-Memory Task Service

**File:** `src/main/kotlin/de/inovex/weblayer/task/service/InMemoryTaskService.kt`

Implement CRUD operations using `ConcurrentHashMap`.

### 1.5a: `create()`

Create a new task and store it.

**Key Concepts:** `AtomicLong.incrementAndGet()`, `Instant.now()`

```bash
./gradlew test --tests "*POST*"
```

### 1.5b: `findAll()`

Return all tasks as a Flow, with optional filtering.

**Key Concepts:** `sortedByDescending`, `asFlow()`, `filter()`, `map()`

```bash
./gradlew test --tests "*GET api tasks should*"
```

### 1.5c: `findById()`

Find a task by ID, return null if not found.

**Key Concepts:** Safe call operator `?.`

```bash
./gradlew test --tests "*GET api tasks id*"
```

### 1.5d: `update()`

Update a task using partial data.

**Key Concepts:** `copy()`, Elvis operator `?:`

```bash
./gradlew test --tests "*PUT*"
```

### 1.5e: `delete()`

Delete a task and return success status.

**Key Concepts:** `ConcurrentHashMap.remove()`

```bash
./gradlew test --tests "*DELETE*"
```

### 1.5f: `search()`

Search tasks by title or description.

**Key Concepts:** Case-insensitive string matching

```bash
./gradlew test --tests "*search*"
```

---

## ✅ Full Verification

When all exercises are complete:

```bash
./gradlew test
```

**Expected:** All tests passing

---

## 📁 Solutions

Solutions are in: `src/main/kotlin/de/inovex/weblayer/solutions/WebLayerSolutions.kt`

**⚠️ Try to complete the exercises before looking at solutions!**

---

## 🔧 Kotlinx Serialization

This module uses **kotlinx-serialization** instead of Jackson:

- Add `@Serializable` to data classes and enums for JSON support
- Use `@Serializable(with = InstantSerializer::class)` for `java.time.Instant` fields
- Custom serializers are in `config/serialization/`
- Enums are serialized by name automatically
