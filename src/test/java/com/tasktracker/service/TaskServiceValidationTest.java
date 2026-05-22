package com.tasktracker.service;

import com.tasktracker.model.Task;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Parameterized validation tests for {@link TaskServiceImpl}.
 * Uses @ParameterizedTest to remove repetitive validation test code.
 */
@DisplayName("TaskServiceImpl – Parameterized Validation")
class TaskServiceValidationTest {

    private final TaskServiceImpl service = new TaskServiceImpl();

    // ------------------------------------------------------------------ //
    //  Invalid title scenarios
    // ------------------------------------------------------------------ //

    @ParameterizedTest(name = "title=''{0}'' should be rejected")
    @CsvSource({
            "' '",
            "'   '",
            "'\t'",
            "''"
    })
    @DisplayName("rejects blank/whitespace-only titles")
    void rejectsBlankTitles(String title) {
        assertThrows(IllegalArgumentException.class,
                () -> service.addTask(title, "some description"));
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("rejects null title")
    void rejectsNullTitle(String title) {
        assertThrows(IllegalArgumentException.class,
                () -> service.addTask(title, "desc"));
    }

    @ParameterizedTest(name = "title=''{0}'' should be accepted")
    @CsvSource({
            "Meeting notes",
            "a",
            "Deploy v2.0 to production"
    })
    @DisplayName("accepts valid non-empty titles")
    void acceptsValidTitles(String title) {
        Task task = service.addTask(title, "");
        assertEquals(title.trim(), task.getTitle());
    }

    // ------------------------------------------------------------------ //
    //  Mark completed edge-cases
    // ------------------------------------------------------------------ //

    static Stream<Integer> nonExistentIds() {
        return Stream.of(0, -1, 99, Integer.MAX_VALUE);
    }

    @ParameterizedTest(name = "id={0} → TaskNotFoundException")
    @MethodSource("nonExistentIds")
    @DisplayName("markCompleted throws for non-existent IDs")
    void markCompletedThrowsForNonExistentIds(int id) {
        assertThrows(TaskNotFoundException.class,
                () -> service.markCompleted(id));
    }

    @ParameterizedTest(name = "id={0} → TaskNotFoundException")
    @MethodSource("nonExistentIds")
    @DisplayName("deleteTask throws for non-existent IDs")
    void deleteTaskThrowsForNonExistentIds(int id) {
        assertThrows(TaskNotFoundException.class,
                () -> service.deleteTask(id));
    }
}
