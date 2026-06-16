package com.alpardfm.cleancode.service

import com.alpardfm.cleancode.domain.*
import com.alpardfm.cleancode.repository.InMemoryTaskRepository
import com.alpardfm.cleancode.shared.Logger
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Unit tests for TaskServiceImpl.
 *
 * Single concept per test — each test tests ONE scenario only.
 * Tests are isolated — each gets a fresh service instance.
 */
class TaskServiceImplTest {

    /** Create a fresh service for each test. No shared state — avoids side effects. */
    private fun createService(): TaskService {
        val repository = InMemoryTaskRepository()
        val logger = object : Logger {
            override fun info(message: String) {}
            override fun error(message: String) {}
            override fun warn(message: String) {}
        }
        return TaskServiceImpl(repository = repository, logger = logger)
    }

    @Nested
    @DisplayName("createTask")
    inner class CreateTaskTests {

        @Test
        @DisplayName("creates task with valid input")
        fun createsTaskWithValidInput() {
            val service = createService()

            val task = service.createTask(CreateTaskRequest(title = "Write tests", description = "Cover all"))

            assertEquals("Write tests", task.title)
            assertEquals("Cover all", task.description)
            assertEquals(TaskStatus.PENDING.value, task.status)
            assertNotNull(task.id)
            assertNotNull(task.createdAt)
        }

        @Test
        @DisplayName("throws ValidationException for empty title")
        fun throwsForEmptyTitle() {
            val service = createService()

            assertThrows<ValidationException> {
                service.createTask(CreateTaskRequest(title = ""))
            }
        }

        @Test
        @DisplayName("throws ValidationException for blank title")
        fun throwsForBlankTitle() {
            val service = createService()

            assertThrows<ValidationException> {
                service.createTask(CreateTaskRequest(title = "   "))
            }
        }
    }

    @Nested
    @DisplayName("getTaskById")
    inner class GetTaskByIdTests {

        @Test
        @DisplayName("returns task when exists")
        fun returnsTaskWhenExists() {
            val service = createService()
            val created = service.createTask(CreateTaskRequest(title = "Find me"))

            val found = service.getTaskById(created.id)

            assertEquals(created.id, found.id)
            assertEquals("Find me", found.title)
        }

        @Test
        @DisplayName("throws TaskNotFoundException when not found")
        fun throwsWhenNotFound() {
            val service = createService()

            assertThrows<TaskNotFoundException> {
                service.getTaskById("nonexistent")
            }
        }
    }

    @Nested
    @DisplayName("getAllTasks")
    inner class GetAllTasksTests {

        @Test
        @DisplayName("returns empty list when no tasks")
        fun returnsEmptyList() {
            val service = createService()

            val tasks = service.getAllTasks()

            assertTrue(tasks.isEmpty())
        }

        @Test
        @DisplayName("returns all created tasks")
        fun returnsAllTasks() {
            val service = createService()
            service.createTask(CreateTaskRequest(title = "Task 1"))
            service.createTask(CreateTaskRequest(title = "Task 2"))

            val tasks = service.getAllTasks()

            assertEquals(2, tasks.size)
        }
    }

    @Nested
    @DisplayName("updateTask")
    inner class UpdateTaskTests {

        @Test
        @DisplayName("updates task with valid input")
        fun updatesTask() {
            val service = createService()
            val created = service.createTask(CreateTaskRequest(title = "Original"))

            val updated = service.updateTask(
                created.id,
                UpdateTaskRequest(title = "Updated", description = "New", status = TaskStatus.IN_PROGRESS.value),
            )

            assertEquals("Updated", updated.title)
            assertEquals("New", updated.description)
            assertEquals(TaskStatus.IN_PROGRESS.value, updated.status)
            assertEquals(created.id, updated.id)
        }

        @Test
        @DisplayName("throws ValidationException for invalid status")
        fun throwsForInvalidStatus() {
            val service = createService()
            val created = service.createTask(CreateTaskRequest(title = "Task"))

            assertThrows<ValidationException> {
                service.updateTask(created.id, UpdateTaskRequest("Up", "D", "invalid"))
            }
        }

        @Test
        @DisplayName("throws TaskNotFoundException when not found")
        fun throwsWhenNotFound() {
            val service = createService()

            assertThrows<TaskNotFoundException> {
                service.updateTask("x", UpdateTaskRequest("T", "D", TaskStatus.PENDING.value))
            }
        }
    }

    @Nested
    @DisplayName("deleteTask")
    inner class DeleteTaskTests {

        @Test
        @DisplayName("deletes existing task")
        fun deletesTask() {
            val service = createService()
            val created = service.createTask(CreateTaskRequest(title = "Delete me"))

            service.deleteTask(created.id)

            assertThrows<TaskNotFoundException> {
                service.getTaskById(created.id)
            }
        }

        @Test
        @DisplayName("throws TaskNotFoundException when not found")
        fun throwsWhenNotFound() {
            val service = createService()

            assertThrows<TaskNotFoundException> {
                service.deleteTask("nonexistent")
            }
        }
    }
}
