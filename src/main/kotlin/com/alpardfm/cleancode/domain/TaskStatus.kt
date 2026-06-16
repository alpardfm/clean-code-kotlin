package com.alpardfm.cleancode.domain

/**
 * Task status enum. Searchable, meaningful constants — no magic strings.
 * Kotlin enums are more powerful than Java's — can have properties and methods.
 */
enum class TaskStatus(val value: String) {
    PENDING("pending"),
    IN_PROGRESS("in_progress"),
    COMPLETED("completed");

    companion object {
        /**
         * Check if a string is a valid status.
         * Encapsulates conditional logic — avoids negative conditionals.
         */
        fun isValid(status: String): Boolean =
            entries.any { it.value == status }

        fun fromValue(value: String): TaskStatus =
            entries.find { it.value == value }
                ?: throw ValidationException("Invalid task status: $value")
    }
}
