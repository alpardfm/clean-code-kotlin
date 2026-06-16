package com.alpardfm.cleancode.repository

import com.alpardfm.cleancode.domain.Task
import com.alpardfm.cleancode.domain.TaskNotFoundException
import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory implementation of TaskRepository.
 *
 * Open/Closed: add PostgresTaskRepository without modifying service.
 * Liskov Substitution: any TaskRepository can replace this.
 * Thread-safe via ConcurrentHashMap.
 */
class InMemoryTaskRepository : TaskRepository {

    // Private state — encapsulated, thread-safe.
    private val tasks = ConcurrentHashMap<String, Task>()

    override fun create(task: Task) {
        tasks[task.id] = task
    }

    /**
     * Returns a domain error when not found — explicit error handling, never ignored.
     */
    override fun findById(id: String): Task =
        tasks[id] ?: throw TaskNotFoundException(id)

    /**
     * Return all tasks as a new list — no shared mutable state exposed.
     */
    override fun findAll(): List<Task> =
        tasks.values.toList()

    override fun update(task: Task) {
        if (!tasks.containsKey(task.id)) {
            throw TaskNotFoundException(task.id)
        }
        tasks[task.id] = task
    }

    override fun delete(id: String) {
        if (!tasks.containsKey(id)) {
            throw TaskNotFoundException(id)
        }
        tasks.remove(id)
    }
}
