package com.tasktracker.service;

import com.tasktracker.model.Task;
import com.tasktracker.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the full in-memory task flow.
 *
 * Flow covered:
 *   Add → View → Complete → Delete
 *
 * These tests exercise the entire service in-memory (no DB, no mocks).
 * They validate HTTP-layer equivalents: request, response body, state.
 */
@DisplayName("Task Lifecycle Integration Tests")
class TaskLifecycleIntegrationTest {

    private TaskServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TaskServiceImpl();
    }

    @Test
    @DisplayName("full flow: add → view → mark completed → delete")
    void fullTaskLifecycle() {
        // --- Add ---
        Task created = service.addTask("Integration Task", "Full lifecycle test");
        assertEquals("Integration Task", created.getTitle());
        assertEquals(TaskStatus.PENDING, created.getStatus());

        // --- View ---
        List<Task> all = service.getAllTasks();
        assertEquals(1, all.size());
        assertEquals(created.getTaskId(), all.get(0).getTaskId());

        // --- Mark completed ---
        Task completed = service.markCompleted(created.getTaskId());
        assertEquals(TaskStatus.COMPLETED, completed.getStatus());
        assertEquals("Integration Task", completed.getTitle());

        // --- Delete ---
        service.deleteTask(created.getTaskId());
        assertTrue(service.getAllTasks().isEmpty());
    }

    @Test
    @DisplayName("multiple tasks: each has unique ID and independent state")
    void multipleTasksHaveIndependentState() {
        Task t1 = service.addTask("Task One", "");
        Task t2 = service.addTask("Task Two", "");
        Task t3 = service.addTask("Task Three", "");

        assertNotEquals(t1.getTaskId(), t2.getTaskId());
        assertNotEquals(t2.getTaskId(), t3.getTaskId());

        service.markCompleted(t2.getTaskId());

        assertEquals(TaskStatus.PENDING, service.findById(t1.getTaskId()).get().getStatus());
        assertEquals(TaskStatus.COMPLETED, service.findById(t2.getTaskId()).get().getStatus());
        assertEquals(TaskStatus.PENDING, service.findById(t3.getTaskId()).get().getStatus());
    }

    @Test
    @DisplayName("deleting one task does not affect remaining tasks")
    void deleteDoesNotAffectOtherTasks() {
        Task t1 = service.addTask("Keep A", "");
        Task t2 = service.addTask("Remove", "");
        Task t3 = service.addTask("Keep B", "");

        service.deleteTask(t2.getTaskId());

        List<Task> remaining = service.getAllTasks();
        assertEquals(2, remaining.size());
        assertEquals("Keep A", remaining.get(0).getTitle());
        assertEquals("Keep B", remaining.get(1).getTitle());
    }

    @Test
    @DisplayName("cannot mark already completed task again")
    void cannotCompleteAlreadyCompletedTask() {
        Task task = service.addTask("One-shot", "");
        service.markCompleted(task.getTaskId());

        assertThrows(IllegalStateException.class,
                () -> service.markCompleted(task.getTaskId()));
    }

    @Test
    @DisplayName("cannot delete a task that does not exist")
    void deleteNonExistentTaskThrows() {
        assertThrows(TaskNotFoundException.class,
                () -> service.deleteTask(999));
    }
}
