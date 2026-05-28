package com.tasktracker.cli;

import com.tasktracker.model.Task;
import com.tasktracker.model.Task.TaskBuilder;
import com.tasktracker.model.TaskStatus;
import com.tasktracker.service.TaskNotFoundException;
import com.tasktracker.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link MenuHandler} using Mockito to mock {@link TaskService}.
 * Verifies interactions: when service methods are called, what they're called with.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MenuHandler – Mocked Service Tests")
class MenuHandlerTest {
 
    @Mock
    private TaskService taskService;

    private Task sampleTask;
//This function will run before every test case
    @BeforeEach
    void setUp() {
        sampleTask = new TaskBuilder()
                .taskId(1)
                .title("Sample Task")
                .description("desc")
                .status(TaskStatus.PENDING)
                .build();
    }

    private MenuHandler handlerWithInput(String input) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        return new MenuHandler(taskService, scanner);
    }

    @Test
    @DisplayName("choice 1 calls taskService.addTask() with user input")
    void addTaskCallsService() {
        when(taskService.addTask("Buy milk", "grocery")).thenReturn(sampleTask);

        // menu → 1 → title → description → 5 → exit
        MenuHandler handler = handlerWithInput("1\nBuy milk\ngrocery\n5\n");
        handler.run();

        verify(taskService).addTask("Buy milk", "grocery");
    }

    @Test
    @DisplayName("choice 2 calls taskService.getAllTasks()")
    void viewTasksCallsGetAllTasks() {
        when(taskService.getAllTasks()).thenReturn(List.of(sampleTask));

        MenuHandler handler = handlerWithInput("2\n5\n");
        handler.run();

        verify(taskService).getAllTasks();
    }

    @Test
    @DisplayName("choice 3 calls taskService.markCompleted() with given id")
    void markCompletedCallsService() {
        when(taskService.markCompleted(1)).thenReturn(sampleTask);

        MenuHandler handler = handlerWithInput("3\n1\n5\n");
        handler.run();

        verify(taskService).markCompleted(1);
    }

    @Test
    @DisplayName("choice 3 handles TaskNotFoundException gracefully")
    void markCompletedHandlesNotFoundException() {
        when(taskService.markCompleted(99)).thenThrow(new TaskNotFoundException(99));

        MenuHandler handler = handlerWithInput("3\n99\n5\n");
        assertDoesNotThrow(handler::run);
        verify(taskService).markCompleted(99);
    }

    @Test
    @DisplayName("choice 4 calls taskService.deleteTask() with given id")
    void deleteTaskCallsService() {
        doNothing().when(taskService).deleteTask(1);

        MenuHandler handler = handlerWithInput("4\n1\n5\n");
        handler.run();

        verify(taskService).deleteTask(1);
    }

    @Test
    @DisplayName("choice 4 handles TaskNotFoundException gracefully")
    void deleteTaskHandlesNotFoundException() {
        doThrow(new TaskNotFoundException(5)).when(taskService).deleteTask(5);

        MenuHandler handler = handlerWithInput("4\n5\n5\n");
        assertDoesNotThrow(handler::run);
    }

    @Test
    @DisplayName("invalid menu choice is handled without crash")
    void invalidChoiceIsHandledGracefully() {
        MenuHandler handler = handlerWithInput("9\n5\n");
        assertDoesNotThrow(handler::run);
        verifyNoInteractions(taskService);
    }

    @Test
    @DisplayName("handleChoice returns false on EXIT")
    void handleChoiceReturnsFalseOnExit() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("".getBytes()));
        MenuHandler handler = new MenuHandler(taskService, scanner);

        assertFalse(handler.handleChoice(5));
    }

    @Test
    @DisplayName("handleChoice returns true for valid non-exit choices")
    void handleChoiceReturnsTrueForNonExit() {
        when(taskService.getAllTasks()).thenReturn(List.of());
        Scanner scanner = new Scanner(new ByteArrayInputStream("".getBytes()));
        MenuHandler handler = new MenuHandler(taskService, scanner);

        assertTrue(handler.handleChoice(2));
    }
}
