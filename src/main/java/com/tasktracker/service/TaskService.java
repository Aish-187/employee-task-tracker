package com.tasktracker.service;

import com.tasktracker.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Contract for task management operations.
 */
public interface TaskService {

    Task addTask(String title, String description);

    List<Task> getAllTasks();

    Optional<Task> findById(int taskId);

    Task markCompleted(int taskId);

    void deleteTask(int taskId);
}
