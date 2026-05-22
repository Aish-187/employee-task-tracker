package com.tasktracker.service;

/**
 * Thrown when a task with a given ID cannot be found.
 */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(int taskId) {
        super("Task not found with id: " + taskId);
    }
}
