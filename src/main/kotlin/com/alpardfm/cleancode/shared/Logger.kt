package com.alpardfm.cleancode.shared

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Logger contract. Interface Segregation: only the methods actually needed.
 * Open/Closed: swap for SLF4J/Logback without modifying consumers.
 */
interface Logger {
    fun info(message: String)
    fun error(message: String)
    fun warn(message: String)
}

/**
 * Simple console logger implementation.
 */
class ConsoleLogger(private val prefix: String) : Logger {

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    override fun info(message: String) = log("INFO", message)
    override fun error(message: String) = log("ERROR", message)
    override fun warn(message: String) = log("WARN", message)

    private fun log(level: String, message: String) {
        val timestamp = LocalDateTime.now().format(formatter)
        println("[$prefix] $timestamp $level: $message")
    }
}
