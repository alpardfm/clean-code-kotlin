package com.alpardfm.cleancode.repository

import com.alpardfm.cleancode.domain.Task

/**
 * Task persistence contract.
 *
 * Interface Segregation: consumers only depend on methods they actually use.
 * Dependency Inversion: service layer depends on this abstraction.
 * Open/Closed: new implementations can be added without modifying existing code.
 */
interface TaskRepository {
    fun create(task: Task)
    fun findById(id: String): Task
    fun findAll(): List<Task>
    fun update(task: Task)
    fun delete(id: String)
}
