package com.alpardfm.cleancode.service

import com.alpardfm.cleancode.domain.*
import com.alpardfm.cleancode.repository.TaskRepository
import com.alpardfm.cleancode.shared.Logger
import java.time.Instant

/**
 * TaskService interface — consumers depend on this abstraction.
 * Interface Segregation: handler depends only on methods it uses.
 */
interface TaskService {
    fun createTask(request: CreateTaskRequest): Task
    fun getTaskById(id: String): Task
    fun getAllTasks(): List<Task>
    fun updateTask(id: String, request: UpdateTaskRequest): Task
    fun deleteTask(id: String)
}

/**
 * Business logic implementation.
 *
 * Single Responsibility: orchestrates business rules, delegates persistence.
 * Dependency Inversion: receives interfaces via constructor.
 */
class TaskServiceImpl(
    private val repository: TaskRepository,
    private val logger: Logger,
) : TaskService {

    /**
     * Validate input and create a new task.
     * Each function does one thing at one level of abstraction.
     */
    override fun createTask(request: CreateTaskRequest): Task {
        request.validate()

        val task = request.toTask()
        repository.create(task)

        logger.info("Task created: id=${task.id} title=${task.title}")
        return task
    }

    /** Retrieve a single task — does one thing. */
    override fun getTaskById(id: String): Task =
        repository.findById(id)

    /** Retrieve all tasks. */
    override fun getAllTasks(): List<Task> =
        repository.findAll()

    /**
     * Validate input, then update the task.
     * Uses Kotlin's copy() — no mutation of original, avoids side effects.
     */
    override fun updateTask(id: String, request: UpdateTaskRequest): Task {
        request.validate()

        val existing = repository.findById(id)

        // copy() creates a new instance — no mutation, no side effects.
        val updated = existing.copy(
            title = request.title,
            description = request.description,
            status = request.status,
            updatedAt = Instant.now().toString(),
        )

        repository.update(updated)
        logger.info("Task updated: id=$id")
        return updated
    }

    /** Remove a task by ID. */
    override fun deleteTask(id: String) {
        repository.delete(id)
        logger.info("Task deleted: id=$id")
    }
}
