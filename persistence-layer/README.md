# Persistence Layer - Kotlin Spring Boot Training

Advanced R2DBC patterns: converters, complex queries, batch operations, and optimistic locking.

## 🎯 Learning Objectives

- R2DBC custom converters for type mapping
- Complex SQL queries with `@Query`
- Batch operations with `@Modifying`
- Optimistic locking with `@Version`
- Database schema design and constraints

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

| Exercise | Topic | Test Command |
|----------|-------|--------------|
| 3.1a-e | R2DBC Converters | `./gradlew test --tests "*ConverterExerciseTest*"` |
| 3.2a-c | Complex Queries | `./gradlew test --tests "*RepositoryQueryExerciseTest*"` |
| 3.3a-c | Batch Operations | `./gradlew test --tests "*BatchOperationsExerciseTest*"` |
| 3.4 | Optimistic Locking | Study `TaskEntity.kt` and `TaskService.kt` |
| 3.5a-b | Entity Relationships | Create DTOs in `TaskWithGroupDto.kt` |
| 3.6a-d | Schema Constraints | Modify `schema.sql` |

---

## Exercise 3.1: R2DBC Converters

**File:** `src/main/kotlin/de/inovex/persistencelayer/config/converter/EnumConverters.kt`

Create converters that automatically convert between Kotlin enums and database Strings.

### 3.1a-b: TaskPriority Converters

```kotlin
@WritingConverter  // Kotlin -> Database
class TaskPriorityWriteConverter : Converter<TaskPriority, String>

@ReadingConverter  // Database -> Kotlin
class TaskPriorityReadConverter : Converter<String, TaskPriority>
```

### 3.1c-d: TaskStatus Converters

Same pattern for TaskStatus enum.

### 3.1e: Register Converters

**File:** `src/main/kotlin/de/inovex/persistencelayer/config/DatabaseConfiguration.kt`

Uncomment the converter registration after implementing 3.1a-d.

**Verify:**

```bash
./gradlew test --tests "*ConverterExerciseTest*"
```

---

## Exercise 3.2: Complex Repository Queries

**File:** `src/main/kotlin/de/inovex/persistencelayer/repository/TaskRepository.kt`

Write custom SQL queries using `@Query` annotation.

### 3.2a: Find Overdue Tasks

Write a query that finds tasks where:
- `due_date < :now`
- `status NOT IN ('DONE', 'CANCELLED')`

### 3.2b: Pagination

Write a query with:
- WHERE priority = :priority
- ORDER BY created_at DESC
- LIMIT :limit OFFSET :offset

### 3.2c: Date Range

Write a query with:
- WHERE due_date BETWEEN :start AND :end
- ORDER BY due_date ASC

**Verify:**

```bash
./gradlew test --tests "*RepositoryQueryExerciseTest*"
```

---

## Exercise 3.3: Batch Operations

**File:** `src/main/kotlin/de/inovex/persistencelayer/repository/TaskRepository.kt`

Write modifying queries for bulk updates/deletes.

### 3.3a: Batch Update Status

```kotlin
@Modifying
@Query("UPDATE tasks SET status = :newStatus WHERE id IN (:ids)")
suspend fun updateStatusForIds(ids: List<Long>, newStatus: String): Int
```

### 3.3b: Delete by Group

Delete all tasks belonging to a group.

### 3.3c: Batch Update Priority

Update priority for all tasks with a specific old priority.

**Verify:**

```bash
./gradlew test --tests "*BatchOperationsExerciseTest*"
```

---

## Exercise 3.4: Optimistic Locking

**Study Files:**
- `src/main/kotlin/de/inovex/persistencelayer/entity/TaskEntity.kt`
- `src/main/kotlin/de/inovex/persistencelayer/service/TaskService.kt`

### 3.4a: Version Field

The `@Version` annotation enables optimistic locking:

```kotlin
@Version
val version: Long = 0
```

Spring automatically:
- Increments version on each save
- Throws `OptimisticLockingFailureException` if version mismatch

### 3.4b: Handling Conflicts

Study how `TaskServiceImpl.update()` handles the exception.

**No tests** - this is a study exercise. Understand the pattern.

---

## Exercise 3.5: Entity Relationships

**File:** `src/main/kotlin/de/inovex/persistencelayer/dto/TaskWithGroupDto.kt`

### 3.5a: TaskSummaryDto

Create a DTO for task summaries with group name from a JOIN.

### 3.5b: GroupStatisticsDto

Create a DTO for group statistics from an aggregation query.

**No automated tests** - implement the DTOs and optionally add repository methods.

---

## Exercise 3.6: Schema Constraints

**File:** `src/main/resources/schema.sql`

### 3.6a-b: CHECK Constraints

Uncomment the CHECK constraints for valid priority and status values:

```sql
CONSTRAINT chk_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'))
```

### 3.6c: UNIQUE Constraint

Uncomment the unique constraint for title within group:

```sql
CONSTRAINT uq_title_per_group UNIQUE (title, group_id)
```

### 3.6d: Study Indexes

Study the index definitions and understand when each type of index is useful.

**No automated tests** - verify by running the application and testing constraints.

---

## ✅ Full Verification

```bash
./gradlew test
```

**Expected:** All exercise tests passing after implementing the exercises.

---

## 📁 Solutions

Solutions are in: `src/main/kotlin/de/inovex/persistencelayer/solutions/PersistenceLayerSolutions.kt`

**⚠️ Try to complete the exercises before looking at solutions!**

---

## 📚 Reference Implementation

The following files are **complete working implementations** for reference:

- `TaskService.kt` - Full service with batch operations
- `TaskEntity.kt` - Entity with `@Version` for optimistic locking
- `schema.sql` - Schema with indexes and commented constraints
