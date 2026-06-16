# 🧹 Clean Code Kotlin

A simple REST API (Task Manager) built in Kotlin that adopts **all principles** from [clean-code-javascript](https://github.com/ryanmcdermott/clean-code-javascript) by Robert C. Martin, showcasing idiomatic Kotlin features.

No Spring, no Ktor. Pure Kotlin + built-in `com.sun.net.httpserver`. This project demonstrates how Kotlin's language features naturally align with clean code principles.

## Table of Contents

1. [Quick Start](#quick-start)
2. [Project Structure](#project-structure)
3. [API Endpoints](#api-endpoints)
4. [Clean Code Principles Applied](#clean-code-principles-applied)
   - [Variables](#1-variables)
   - [Functions](#2-functions)
   - [Objects and Data Structures](#3-objects-and-data-structures)
   - [Classes](#4-classes)
   - [SOLID](#5-solid)
   - [Testing](#6-testing)
   - [Concurrency](#7-concurrency)
   - [Error Handling](#8-error-handling)
   - [Formatting](#9-formatting)
   - [Comments](#10-comments)
5. [Kotlin Bonus: Idiomatic Features](#kotlin-bonus-idiomatic-features)

---

## Quick Start

```bash
# Run the server
make run

# Run tests
make test

# Build
make build

# Test with curl
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn Clean Code","description":"Read and practice"}'

curl http://localhost:8080/tasks
```

---

## Project Structure

```
clean-code-kotlin/
├── src/
│   ├── main/kotlin/com/alpardfm/cleancode/
│   │   ├── Main.kt                    # Entry point
│   │   ├── config/Config.kt           # Configuration (data class)
│   │   ├── domain/
│   │   │   ├── Task.kt                # Entities, DTOs, errors, validation
│   │   │   └── TaskStatus.kt          # Status enum
│   │   ├── handler/TaskHandler.kt     # HTTP handlers
│   │   ├── repository/
│   │   │   ├── TaskRepository.kt      # Repository interface
│   │   │   └── InMemoryTaskRepository.kt
│   │   ├── server/Server.kt           # HTTP server + routing
│   │   ├── service/TaskService.kt     # Service interface + impl
│   │   └── shared/
│   │       ├── Logger.kt              # Logger interface + impl
│   │       ├── JsonParser.kt          # JSON utilities
│   │       └── JsonResponse.kt        # Response extension functions
│   └── test/kotlin/com/alpardfm/cleancode/
│       └── service/TaskServiceImplTest.kt
├── .gitignore
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew / gradlew.bat
├── Makefile
└── README.md
```

---

## API Endpoints

| Method | Path         | Description      |
|--------|--------------|------------------|
| GET    | /health      | Health check     |
| GET    | /tasks       | List all tasks   |
| POST   | /tasks       | Create a task    |
| GET    | /tasks/{id}  | Get task by ID   |
| PUT    | /tasks/{id}  | Update a task    |
| DELETE | /tasks/{id}  | Delete a task    |

---

## Clean Code Principles Applied

### 1. Variables

> **Reference**: [clean-code-javascript#variables](https://github.com/ryanmcdermott/clean-code-javascript#variables)

#### ✅ Meaningful names + val (immutable by default)

```kotlin
// ❌ Bad
var s = ""; var d = ""; var st = ""

// ✅ Good — val enforces immutability
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String,
)
```

#### ✅ Searchable names, no magic strings

```kotlin
enum class TaskStatus(val value: String) {
    PENDING("pending"),
    IN_PROGRESS("in_progress"),
    COMPLETED("completed");
}
```

#### ✅ Default parameters (Kotlin native feature)

```kotlin
// No need for overloading or short-circuiting
data class CreateTaskRequest(
    val title: String,
    val description: String = "",  // Default value, clean
)
```

---

### 2. Functions

> **Reference**: [clean-code-javascript#functions](https://github.com/ryanmcdermott/clean-code-javascript#functions)

#### ✅ Extension functions — idiomatic "functions do one thing"

```kotlin
// ✅ Each extension function has a single responsibility
fun CreateTaskRequest.validate() { ... }
fun CreateTaskRequest.toTask(): Task { ... }
fun Task.toJson(): String { ... }
fun List<Task>.toJsonArray(): String { ... }
fun HttpExchange.respondSuccess(statusCode: Int, jsonData: String?) { ... }
fun HttpExchange.respondError(statusCode: Int, message: String) { ... }
```

#### ✅ No flags as parameters — 'when' expression

```kotlin
// ✅ Good — separate branches, no boolean flags
fun handleTasks(exchange: HttpExchange) {
    when (exchange.requestMethod) {
        "GET" -> getAllTasks(exchange)
        "POST" -> createTask(exchange)
        else -> exchange.respondError(405, "Method not allowed")
    }
}
```

#### ✅ Avoid side effects — data class copy()

```kotlin
// ✅ copy() creates a NEW instance — no mutation
val updated = existing.copy(
    title = request.title,
    description = request.description,
    status = request.status,
    updatedAt = Instant.now().toString(),
)
```

---

### 3. Objects and Data Structures

> **Reference**: [clean-code-javascript#objects-and-data-structures](https://github.com/ryanmcdermott/clean-code-javascript#objects-and-data-structures)

#### ✅ Data classes — immutable by default

```kotlin
// val = immutable, data class = equals/hashCode/copy/toString auto-generated
data class Task(val id: String, val title: String, ...)
data class AppConfig(val port: Int)
```

#### ✅ Private members

```kotlin
class InMemoryTaskRepository : TaskRepository {
    private val tasks = ConcurrentHashMap<String, Task>()
}
```

---

### 4. Classes

> **Reference**: [clean-code-javascript#classes](https://github.com/ryanmcdermott/clean-code-javascript#classes)

#### ✅ Sealed class hierarchy for domain errors

```kotlin
// Sealed = exhaustive when expressions, no forgotten cases
sealed class DomainException(message: String) : RuntimeException(message)
class TaskNotFoundException(taskId: String) : DomainException("Task not found: $taskId")
class ValidationException(message: String) : DomainException(message)
```

#### ✅ Composition over inheritance

```kotlin
class TaskServiceImpl(
    private val repository: TaskRepository,  // HAS-A
    private val logger: Logger,              // HAS-A
) : TaskService { ... }
```

---

### 5. SOLID

> **Reference**: [clean-code-javascript#solid](https://github.com/ryanmcdermott/clean-code-javascript#solid)

#### ✅ SRP — each file/class has one reason to change
#### ✅ OCP — implement TaskRepository interface for new storage
#### ✅ LSP — any TaskRepository is substitutable
#### ✅ ISP — lean interfaces (TaskRepository, Logger, TaskService)
#### ✅ DIP — constructor injection with interfaces

```kotlin
// Main.kt wires abstractions
val taskRepository = InMemoryTaskRepository()
val taskService = TaskServiceImpl(repository = taskRepository, logger = logger)
val taskHandler = TaskHandler(taskService = taskService)
```

---

### 6. Testing

> **Reference**: [clean-code-javascript#testing](https://github.com/ryanmcdermott/clean-code-javascript#testing)

#### ✅ Single concept per test, isolated state

```kotlin
@Test fun createsTaskWithValidInput() { ... }
@Test fun throwsForEmptyTitle() { ... }
@Test fun returnsTaskWhenExists() { ... }

// Fresh service per test
private fun createService(): TaskService {
    val repository = InMemoryTaskRepository()
    return TaskServiceImpl(repository = repository, logger = silentLogger)
}
```

---

### 7. Concurrency

> **Reference**: [clean-code-javascript#concurrency](https://github.com/ryanmcdermott/clean-code-javascript#concurrency)

#### ✅ ConcurrentHashMap + immutable data classes
#### ✅ Graceful shutdown via shutdown hook

---

### 8. Error Handling

> **Reference**: [clean-code-javascript#error-handling](https://github.com/ryanmcdermott/clean-code-javascript#error-handling)

#### ✅ runCatching + sealed class (Kotlin idiomatic)

```kotlin
runCatching { taskService.createTask(request) }
    .onSuccess { task -> exchange.respondSuccess(201, task.toJson()) }
    .onFailure { error -> exchange.handleDomainError(error) }
```

#### ✅ Exhaustive 'when' with sealed class

```kotlin
when (error) {
    is TaskNotFoundException -> respondError(404, error.message)
    is ValidationException -> respondError(400, error.message)
    else -> respondError(500, "Internal server error")
}
```

---

### 9. Formatting

Kotlin conventions: camelCase functions, PascalCase classes, UPPER_CASE constants. Use `ktlint` or `detekt` to automate.

### 10. Comments

KDoc explains WHY. No commented-out code. No journal comments.

---

## Kotlin Bonus: Idiomatic Features

| Feature | Clean Code Principle |
|---------|---------------------|
| `val` (immutable) | No side effects |
| `data class` | Immutable entities, no boilerplate |
| `copy()` | Update without mutation |
| Default parameters | No short-circuiting, clean defaults |
| Extension functions | Functions do one thing, attached to context |
| `sealed class` | Exhaustive error handling, no forgotten cases |
| `when` expression | No flags, no if-else chains |
| `runCatching` | Functional error handling |
| Named arguments | Self-documenting function calls |
| Null safety (`?`, `?:`) | No null-related bugs |
| Top-level functions | No unnecessary class wrappers |
| String templates | Readable string building |

---

## Summary Table

| Principle | Where Applied |
|-----------|---------------|
| Meaningful names | All properties, functions, files |
| Searchable names | `TaskStatus` enum |
| Default parameters | `CreateTaskRequest(description = "")` |
| Functions do one thing | Extension functions, single-purpose methods |
| No flags | `when` expression for routing |
| No side effects | `val`, `data class`, `copy()` |
| No globals | All state in class instances |
| Encapsulate conditionals | `TaskStatus.isValid()`, sealed `when` |
| Composition over inheritance | Constructor DI |
| SOLID | Interfaces, DI, single responsibility |
| Single concept per test | Nested test classes |
| Thread safety | ConcurrentHashMap + immutable data |
| Never ignore errors | `runCatching` + sealed hierarchy |
| Comments explain why | KDoc on design decisions |

---

## Inspired By

- [clean-code-javascript](https://github.com/ryanmcdermott/clean-code-javascript) by Ryan McDermott
- [Clean Code](https://www.amazon.com/Clean-Code-Handbook-Software-Craftsmanship/dp/0132350882) by Robert C. Martin
- [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)

## License

MIT
