# Kotlin Spring Boot Training

A hands-on training repository for learning Kotlin with Spring Boot, focusing on WebFlux, Coroutines, and R2DBC.

## 📚 Overview

This training consists of three progressive modules that build a Task Manager backend API:

| Module                | Focus                        | Key Technologies                            |
| --------------------- | ---------------------------- | ------------------------------------------- |
| **web-layer**         | HTTP handling & routing      | WebFlux, coRouter, suspend functions, Flow  |
| **service-layer**     | Business logic & data access | R2DBC, CoroutineCrudRepository, @Query      |
| **persistence-layer** | Full stack with persistence  | R2DBC entities, transactions, complete CRUD |

## 🚀 Getting Started

### Prerequisites

- JDK 17+
- IntelliJ IDEA (recommended) or any Kotlin-compatible IDE

### Running Tests

Each module has tests that verify your implementation. Navigate to a module directory and run:

```bash
cd web-layer
./gradlew test
```

Tests will **fail initially** because the exercise methods contain `TODO()` placeholders.

---

## 📝 Exercises

Each module has its own detailed README with step-by-step instructions:

- 📘 [Web Layer README](web-layer/README.md)
- 📗 [Service Layer README](service-layer/README.md)
- 📙 [Persistence Layer README](persistence-layer/README.md)

### Module 1: Web Layer (`web-layer/`)

| Exercise | Topic                  | Test Command                                     |
| -------- | ---------------------- | ------------------------------------------------ |
| 1.1      | TaskPriority enum      | `./gradlew test --tests "*TaskPriorityTest*"`    |
| 1.2      | TaskStatus enum        | `./gradlew test --tests "*TaskStatusTest*"`      |
| 1.3      | Task DTOs              | `./gradlew test --tests "*TaskDtosTest*"`        |
| 1.4      | Router Configuration   | `./gradlew test --tests "*TaskIntegrationTest*"` |
| 1.5a-f   | Service Implementation | `./gradlew test --tests "*TaskIntegrationTest*"` |

---

### Module 2: Service Layer (`service-layer/`)

| Exercise | Topic                  | Test Command                                     |
| -------- | ---------------------- | ------------------------------------------------ |
| 2.1a-f   | Service Implementation | `./gradlew test --tests "*TaskIntegrationTest*"` |

---

### Module 3: Persistence Layer (`persistence-layer/`)

| Exercise | Topic                  | Test Command                                     |
| -------- | ---------------------- | ------------------------------------------------ |
| 3.1a-f   | Service Implementation | `./gradlew test --tests "*TaskIntegrationTest*"` |

---

## ✅ Verification Summary

| Module            | Command          | Expected Passing Tests             |
| ----------------- | ---------------- | ---------------------------------- |
| web-layer         | `./gradlew test` | 46 tests (unit + integration)      |
| service-layer     | `./gradlew test` | All task & group integration tests |
| persistence-layer | `./gradlew test` | All task & group integration tests |

---

## 📁 Solutions

Complete solutions are available in each module's `solutions/` directory:

- `web-layer/src/main/kotlin/de/inovex/weblayer/solutions/WebLayerSolutions.kt`
- `service-layer/src/main/kotlin/de/inovex/servicelayer/solutions/ServiceLayerSolutions.kt`
- `persistence-layer/src/main/kotlin/de/inovex/persistencelayer/solutions/PersistenceLayerSolutions.kt`

**⚠️ Try to complete the exercises before looking at solutions!**

---

## 🎯 Learning Objectives

After completing this training, you will understand:

1. **Kotlin Fundamentals**

   - Enum classes with properties
   - Data classes and `copy()`
   - Null safety (`?`, `?.`, `?:`, `!!`)
   - Extension functions
   - Computed properties

2. **Kotlin Coroutines**

   - `suspend` functions
   - `Flow<T>` for async streams
   - `asFlow()`, `map()`, `filter()`, `toList()`

3. **Spring WebFlux**

   - Functional endpoints with `coRouter`
   - `ServerRequest` and `ServerResponse`
   - `awaitBody()` and `bodyValueAndAwait()`

4. **Spring Data R2DBC**
   - `CoroutineCrudRepository`
   - Query derivation from method names
   - Custom `@Query` annotations
   - Reactive database access
