package com.tasktracker.service;

import com.tasktracker.model.Task;
import com.tasktracker.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TaskServiceImpl}.
 * No mocking needed – service has no external dependencies.
 */
@DisplayName("TaskServiceImpl")
class TaskServiceImplTest {

    private TaskServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TaskServiceImpl();
    }

    // ------------------------------------------------------------------ //
    //  Add Task
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("addTask()")
    class AddTask {

        @Test
        @DisplayName("assigns auto-incremented IDs starting from 1")
        void assignsAutoIncrementedId() {
            Task first = service.addTask("First", "");
            Task second = service.addTask("Second", "");

            assertEquals(1, first.getTaskId());
            assertEquals(2, second.getTaskId());
        }

        @Test
        @DisplayName("stores task with correct title and PENDING status")
        void storesTaskWithCorrectTitleAndPendingStatus() {
            Task task = service.addTask("Prepare presentation", "Q3 review");

            assertEquals("Prepare presentation", task.getTitle());
            assertEquals("Q3 review", task.getDescription());
            assertEquals(TaskStatus.PENDING, task.getStatus());
        }

        @Test
        @DisplayName("trims whitespace from title")
        void trimsTitleWhitespace() {
            Task task = service.addTask("  Sprint planning  ", "");

            assertEquals("Sprint planning", task.getTitle());
        }

        @Test
        @DisplayName("allows empty description")
        void allowsEmptyDescription() {
            Task task = service.addTask("Stand-up", "");

            assertEquals("", task.getDescription());
        }

        @Test
        @DisplayName("throws when title is null")
        void throwsWhenTitleIsNull() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.addTask(null, "desc")
            );
            assertEquals("Task title must not be empty.", ex.getMessage());
        }

        @Test
        @DisplayName("throws when title is blank")
        void throwsWhenTitleIsBlank() {
            assertThrows(IllegalArgumentException.class,
                    () -> service.addTask("   ", "desc"));
        }
    }

    // ------------------------------------------------------------------ //
    //  Get All Tasks
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("getAllTasks()")
    class GetAllTasks {

        @Test
        @DisplayName("returns empty list when no tasks added")
        void returnsEmptyListInitially() {
            assertTrue(service.getAllTasks().isEmpty());
        }

        @Test
        @DisplayName("returns all added tasks")
        void returnsAllAddedTasks() {
            service.addTask("Task A", "");
            service.addTask("Task B", "");

            List<Task> tasks = service.getAllTasks();

            assertEquals(2, tasks.size());
        }

        @Test
        @DisplayName("returned list is unmodifiable")
        void returnedListIsUnmodifiable() {
            service.addTask("Task A", "");
            List<Task> tasks = service.getAllTasks();

            assertThrows(UnsupportedOperationException.class,
                    () -> tasks.remove(0));
        }
    }

    // ------------------------------------------------------------------ //
    //  Mark Completed
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("markCompleted()")
    class MarkCompleted {

        @Test
        @DisplayName("changes status to COMPLETED")
        void changesStatusToCompleted() {
            Task task = service.addTask("Review PR", "");

            Task result = service.markCompleted(task.getTaskId());

            assertEquals(TaskStatus.COMPLETED, result.getStatus());
        }

        @Test
        @DisplayName("returns the same task that was updated")
        void returnsSameTaskInstance() {
            Task task = service.addTask("Write tests", "");

            Task result = service.markCompleted(task.getTaskId());

            assertEquals(task.getTaskId(), result.getTaskId());
            assertEquals("Write tests", result.getTitle());
        }

        @Test
        @DisplayName("throws TaskNotFoundException for unknown id")
        void throwsForUnknownId() {
            TaskNotFoundException ex = assertThrows(
                    TaskNotFoundException.class,
                    () -> service.markCompleted(99)
            );
            assertTrue(ex.getMessage().contains("99"));
        }

        @Test
        @DisplayName("throws IllegalStateException when already completed")
        void throwsWhenAlreadyCompleted() {
            Task task = service.addTask("Deploy", "");
            service.markCompleted(task.getTaskId());

            assertThrows(IllegalStateException.class,
                    () -> service.markCompleted(task.getTaskId()));
        }
    }

    // ------------------------------------------------------------------ //
    //  Delete Task
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("deleteTask()")
    class DeleteTask {

        @Test
        @DisplayName("removes task from the list")
        void removesTaskFromList() {
            Task task = service.addTask("Temp task", "");
            service.deleteTask(task.getTaskId());

            assertTrue(service.getAllTasks().isEmpty());
        }

        @Test
        @DisplayName("throws TaskNotFoundException for unknown id")
        void throwsForUnknownId() {
            assertThrows(TaskNotFoundException.class,
                    () -> service.deleteTask(42));
        }

        @Test
        @DisplayName("only removes target task, leaving others intact")
        void leavesOtherTasksIntact() {
            service.addTask("Keep me", "");
            Task toDelete = service.addTask("Delete me", "");
            service.addTask("Also keep me", "");

            service.deleteTask(toDelete.getTaskId());

            List<Task> remaining = service.getAllTasks();
            assertEquals(2, remaining.size());
            assertTrue(remaining.stream().noneMatch(t -> t.getTaskId() == toDelete.getTaskId()));
        }
    }

    // ------------------------------------------------------------------ //
    //  Find By Id
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("returns present Optional for existing task")
        void returnsPresentOptional() {
            Task task = service.addTask("Find me", "");

            assertTrue(service.findById(task.getTaskId()).isPresent());
        }

        @Test
        @DisplayName("returns empty Optional for missing task")
        void returnsEmptyOptional() {
            assertTrue(service.findById(999).isEmpty());
        }
    }
}
