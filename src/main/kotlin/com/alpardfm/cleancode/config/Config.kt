package com.alpardfm.cleancode.config

/**
 * Application configuration.
 *
 * Uses meaningful, pronounceable names — not abbreviations like 'p' or 'cfg'.
 * Single Responsibility: only handles configuration loading.
 * Immutable data class — no side effects possible.
 */
data class AppConfig(val port: Int)

// Searchable, meaningful constant — no magic numbers.
private const val DEFAULT_PORT = 8080

/**
 * Load configuration from environment variables with sensible defaults.
 * Top-level function — idiomatic Kotlin, no unnecessary class wrapper.
 */
fun loadConfig(): AppConfig {
    val port = System.getenv("APP_PORT")?.toIntOrNull() ?: DEFAULT_PORT
    return AppConfig(port = port)
}
