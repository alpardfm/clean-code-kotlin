package com.alpardfm.cleancode

import com.alpardfm.cleancode.config.loadConfig
import com.alpardfm.cleancode.handler.TaskHandler
import com.alpardfm.cleancode.repository.InMemoryTaskRepository
import com.alpardfm.cleancode.server.createHttpServer
import com.alpardfm.cleancode.service.TaskServiceImpl
import com.alpardfm.cleancode.shared.ConsoleLogger

/**
 * Entry point: wires all dependencies following the Dependency Inversion Principle.
 * High-level modules depend on abstractions (interfaces), not concrete implementations.
 */
fun main() {
    val config = loadConfig()
    val logger = ConsoleLogger(prefix = "CLEAN-CODE-KOTLIN")

    // Dependency Injection: each layer receives its dependencies from outside.
    val taskRepository = InMemoryTaskRepository()
    val taskService = TaskServiceImpl(repository = taskRepository, logger = logger)
    val taskHandler = TaskHandler(taskService = taskService)

    val server = createHttpServer(port = config.port, taskHandler = taskHandler, logger = logger)

    logger.info("Server starting on port ${config.port}")
    server.start()
}
