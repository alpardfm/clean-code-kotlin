package com.alpardfm.cleancode.domain

import java.time.Instant
import java.util.UUID

/**
 * Task entity. Immutable data class — val properties cannot be reassigned.
 * Field names are clear — no redundant prefixes like taskTitle, taskStatus.
 * Data class provides equals, hashCode, toString, copy automatically.
 */
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String,
)

/**
 * Data needed to create a task.
 * Using a dedicated data class instead of multiple function parameters
 * keeps function signatures clean (2 or fewer arguments).
 * Default parameter for description — idiomatic Kotlin.
 */
data class CreateTaskRequest(
    val title: String,
    val description: String = "",
)

/**
 * Data needed to update a task.
 */
data class UpdateTaskRequest(
    val title: String,
    val description: String,
    val status: String,
)

// --- Domain Errors: sealed hierarchy for exhaustive when expressions ---

/**
 * Sealed class allows exhaustive pattern matching with 'when'.
 * More idiomatic than separate exception classes in Kotlin.
 */
sealed class DomainException(message: String) : RuntimeException(message)

class TaskNotFoundException(taskId: String) : DomainException("Task not found: $taskId")
class ValidationException(message: String) : DomainException(message)

// --- Validation: each function does one thing ---

/**
 * Validate a create request. Extension function — idiomatic Kotlin.
 * @throws ValidationException
 */
fun CreateTaskRequest.validate() {
    if (title.isBlank()) {
        throw ValidationException("Task title cannot be empty")
    }
}

/**
 * Validate an update request.
 * @throws ValidationException
 */
fun UpdateTaskRequest.validate() {
    if (title.isBlank()) {
        throw ValidationException("Task title cannot be empty")
    }
    if (!TaskStatus.isValid(status)) {
        throw ValidationException("Invalid task status: $status")
    }
}

/**
 * Create a new Task entity. Pure function — no side effects, no mutation.
 */
fun CreateTaskRequest.toTask(): Task {
    val now = Instant.now().toString()
    return Task(
        id = UUID.randomUUID().toString(),
        title = title,
        description = description,
        status = TaskStatus.PENDING.value,
        createdAt = now,
        updatedAt = now,
    )
}
