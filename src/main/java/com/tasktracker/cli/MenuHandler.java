package com.tasktracker.cli;

import com.tasktracker.model.Task;
import com.tasktracker.service.TaskNotFoundException;
import com.tasktracker.service.TaskService;

import java.util.List;
import java.util.Scanner;

/**
 * Handles menu rendering and user-input dispatching.
 * Keeps {@link Application#main} small by delegating all I/O here.
 */
public class MenuHandler {

    private static final int ADD_TASK = 1;
    private static final int VIEW_TASKS = 2;
    private static final int MARK_COMPLETED = 3;
    private static final int DELETE_TASK = 4;
    private static final int EXIT = 5;

    private final TaskService taskService;
    private final Scanner scanner;

    public MenuHandler(TaskService taskService, Scanner scanner) {
        this.taskService = taskService;
        this.scanner = scanner;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readIntInput("Choose an option: ");
            running = handleChoice(choice);
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("\n===== Employee Task Tracker =====");
        System.out.println("1. Add Task");
        System.out.println("2. View Tasks");
        System.out.println("3. Mark Task as Completed");
        System.out.println("4. Delete Task");
        System.out.println("5. Exit");
    }

    boolean handleChoice(int choice) {
        switch (choice) {
            case ADD_TASK:
                addTask();
                return true;
            case VIEW_TASKS:
                viewTasks();
                return true;
            case MARK_COMPLETED:
                markTaskCompleted();
                return true;
            case DELETE_TASK:
                deleteTask();
                return true;
            case EXIT:
                return false;
            default:
                System.out.println("Invalid option. Please choose between 1 and 5.");
                return true;
        }
    }

    private void addTask() {
        String title = readNonEmptyString("Enter task title: ");
        System.out.print("Enter description (optional, press Enter to skip): ");
        String description = scanner.nextLine().trim();
        Task task = taskService.addTask(title, description);
        System.out.println("Task added: " + task);
    }

    private void viewTasks() {
        List<Task> tasks = taskService.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        System.out.println("\n--- Tasks ---");
        tasks.forEach(System.out::println);
    }

    private void markTaskCompleted() {
        int id = readIntInput("Enter task ID to mark as completed: ");
        try {
            Task task = taskService.markCompleted(id);
            System.out.println("Marked as completed: " + task);
        } catch (TaskNotFoundException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteTask() {
        int id = readIntInput("Enter task ID to delete: ");
        try {
            taskService.deleteTask(id);
            System.out.println("Task " + id + " deleted successfully.");
        } catch (TaskNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field cannot be empty.");
        }
    }
}
