package com.tasktracker.service;

import com.tasktracker.model.Task;
import com.tasktracker.model.Task.TaskBuilder;
import com.tasktracker.model.TaskStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-memory implementation of {@link TaskService}.
 * Thread-safe ID generation; single-threaded CLI usage assumed for list.
 */
public class TaskServiceImpl implements TaskService {

    private static final int INITIAL_ID = 1;

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicInteger idSequence = new AtomicInteger(INITIAL_ID);

    @Override
    public Task addTask(String title, String description) {
        validateTitle(title);
        Task task = new TaskBuilder()
                .taskId(idSequence.getAndIncrement())
                .title(title.trim())
                .description(description)
                .status(TaskStatus.PENDING)
                .build();
        tasks.add(task);
        return task;
    }

    @Override
    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(tasks);
    }

    @Override
    public Optional<Task> findById(int taskId) {
        return tasks.stream()
                .filter(t -> t.getTaskId() == taskId)
                .findFirst();
    }

    @Override
    public Task markCompleted(int taskId) {
        Task task = findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw new IllegalStateException("Task " + taskId + " is already completed.");
        }
        task.setStatus(TaskStatus.COMPLETED);
        return task;
    }

    @Override
    public void deleteTask(int taskId) {
        Task task = findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        tasks.remove(task);
    }

    // ------------------------------------------------------------------ //

    private void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title must not be empty.");
        }
    }
}
