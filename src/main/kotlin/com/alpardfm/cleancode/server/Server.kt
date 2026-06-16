package com.alpardfm.cleancode.server

import com.alpardfm.cleancode.handler.TaskHandler
import com.alpardfm.cleancode.shared.Logger
import com.alpardfm.cleancode.shared.respondError
import com.alpardfm.cleancode.shared.respondSuccess
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress

/**
 * Create an HTTP server with routing and graceful shutdown.
 *
 * Top-level function — no unnecessary class wrapper.
 * Dependency Injection: receives handler and logger from outside.
 */
fun createHttpServer(port: Int, taskHandler: TaskHandler, logger: Logger): HttpServer {
    val server = HttpServer.create(InetSocketAddress(port), 0)

    server.createContext("/") { exchange ->
        routeRequest(exchange, taskHandler, logger)
    }

    // Graceful shutdown on JVM termination
    Runtime.getRuntime().addShutdownHook(Thread {
        logger.info("Received shutdown signal, stopping gracefully...")
        server.stop(5)
        logger.info("Server stopped gracefully")
    })

    return server
}

/**
 * Route requests to handlers. Does one thing: routing.
 */
private fun routeRequest(exchange: HttpExchange, taskHandler: TaskHandler, logger: Logger) {
    val path = exchange.requestURI.path

    try {
        when {
            path == "/health" -> handleHealth(exchange)
            path == "/tasks" -> taskHandler.handleTasks(exchange)
            path.matches(Regex("^/tasks/.+$")) -> {
                val taskId = path.removePrefix("/tasks/")
                taskHandler.handleTaskById(exchange, taskId)
            }
            else -> exchange.respondError(404, "Not found")
        }
    } catch (e: Exception) {
        logger.error("Request handling failed: ${e.message}")
    }
}

/**
 * Simple health check — function does one thing.
 */
private fun handleHealth(exchange: HttpExchange) {
    exchange.responseHeaders.set("Content-Type", "application/json")
    val response = """{"status":"healthy"}""".toByteArray()
    exchange.sendResponseHeaders(200, response.size.toLong())
    exchange.responseBody.use { it.write(response) }
}
