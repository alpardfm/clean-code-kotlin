package com.alpardfm.cleancode.handler

import com.alpardfm.cleancode.domain.*
import com.alpardfm.cleancode.service.TaskService
import com.alpardfm.cleancode.shared.*
import com.sun.net.httpserver.HttpExchange

/**
 * HTTP handler for task operations.
 *
 * Single Responsibility: only HTTP concerns (decode request, encode response).
 * Business logic delegated to service layer.
 */
class TaskHandler(private val taskService: TaskService) {

    /**
     * Route /tasks requests. Uses 'when' expression — no flags as parameters.
     */
    fun handleTasks(exchange: HttpExchange) {
        when (exchange.requestMethod) {
            "GET" -> getAllTasks(exchange)
            "POST" -> createTask(exchange)
            else -> exchange.respondError(405, "Method not allowed")
        }
    }

    /**
     * Route /tasks/{id} requests.
     */
    fun handleTaskById(exchange: HttpExchange, taskId: String) {
        when (exchange.requestMethod) {
            "GET" -> getTaskById(exchange, taskId)
            "PUT" -> updateTask(exchange, taskId)
            "DELETE" -> deleteTask(exchange, taskId)
            else -> exchange.respondError(405, "Method not allowed")
        }
    }

    // --- Each handler does one thing only ---

    private fun createTask(exchange: HttpExchange) {
        val body = exchange.parseBody() ?: return exchange.respondError(400, "Invalid request body")

        runCatching {
            val request = CreateTaskRequest(
                title = body["title"] ?: "",
                description = body["description"] ?: "",
            )
            taskService.createTask(request)
        }.onSuccess { task ->
            exchange.respondSuccess(201, task.toJson())
        }.onFailure { error ->
            exchange.handleDomainError(error)
        }
    }

    private fun getAllTasks(exchange: HttpExchange) {
        val tasks = taskService.getAllTasks()
        exchange.respondSuccess(200, tasks.toJsonArray())
    }

    private fun getTaskById(exchange: HttpExchange, taskId: String) {
        runCatching { taskService.getTaskById(taskId) }
            .onSuccess { task -> exchange.respondSuccess(200, task.toJson()) }
            .onFailure { error -> exchange.handleDomainError(error) }
    }

    private fun updateTask(exchange: HttpExchange, taskId: String) {
        val body = exchange.parseBody() ?: return exchange.respondError(400, "Invalid request body")

        runCatching {
            val request = UpdateTaskRequest(
                title = body["title"] ?: "",
                description = body["description"] ?: "",
                status = body["status"] ?: "",
            )
            taskService.updateTask(taskId, request)
        }.onSuccess { task ->
            exchange.respondSuccess(200, task.toJson())
        }.onFailure { error ->
            exchange.handleDomainError(error)
        }
    }

    private fun deleteTask(exchange: HttpExchange, taskId: String) {
        runCatching { taskService.deleteTask(taskId) }
            .onSuccess { exchange.respondSuccess(204) }
            .onFailure { error -> exchange.handleDomainError(error) }
    }
}

// --- Extension functions (kept close to callers) ---

/**
 * Parse request body as JSON map. Extension function — idiomatic Kotlin.
 */
private fun HttpExchange.parseBody(): Map<String, String>? {
    val raw = requestBody.bufferedReader().readText()
    return parseJsonObject(raw)
}

/**
 * Map domain errors to HTTP responses.
 * Uses 'when' with sealed class — exhaustive, no forgotten cases.
 */
private fun HttpExchange.handleDomainError(error: Throwable) {
    when (error) {
        is TaskNotFoundException -> respondError(404, error.message ?: "Not found")
        is ValidationException -> respondError(400, error.message ?: "Validation failed")
        else -> respondError(500, "Internal server error")
    }
}
