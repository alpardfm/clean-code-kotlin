package com.alpardfm.cleancode.shared

import com.alpardfm.cleancode.domain.Task

/**
 * Minimal JSON utilities. Top-level functions — idiomatic Kotlin.
 * In production, use kotlinx.serialization or Moshi.
 */

/**
 * Parse a simple flat JSON object into a map.
 */
fun parseJsonObject(json: String?): Map<String, String>? {
    if (json.isNullOrBlank()) return null

    return try {
        val trimmed = json.trim()
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return null

        val content = trimmed.substring(1, trimmed.length - 1).trim()
        if (content.isEmpty()) return emptyMap()

        content.split(",")
            .map { it.trim() }
            .filter { it.contains(":") }
            .associate { pair ->
                val colonIndex = pair.indexOf(":")
                val key = pair.substring(0, colonIndex).trim().removeSurrounding("\"")
                val value = pair.substring(colonIndex + 1).trim().removeSurrounding("\"")
                key to value
            }
    } catch (_: Exception) {
        null
    }
}

/**
 * Convert a Task to JSON string. Extension function — idiomatic Kotlin.
 */
fun Task.toJson(): String =
    """{"id":"${id.escapeForJson()}","title":"${title.escapeForJson()}","description":"${description.escapeForJson()}","status":"${status.escapeForJson()}","created_at":"${createdAt.escapeForJson()}","updated_at":"${updatedAt.escapeForJson()}"}"""

/**
 * Convert a list of Tasks to JSON array.
 */
fun List<Task>.toJsonArray(): String =
    joinToString(separator = ",", prefix = "[", postfix = "]") { it.toJson() }

private fun String.escapeForJson(): String =
    replace("\\", "\\\\").replace("\"", "\\\"")
