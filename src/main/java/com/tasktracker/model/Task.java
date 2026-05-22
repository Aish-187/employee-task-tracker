package com.tasktracker.model;

import java.util.Objects;

/**
 * Immutable data model for an employee task.
 * Use {@link TaskBuilder} to construct instances.
 */
public final class Task {

    private final int taskId;
    private final String title;
    private final String description;
    private TaskStatus status;

    private Task(TaskBuilder builder) {
        this.taskId = builder.taskId;
        this.title = builder.title;
        this.description = builder.description;
        this.status = builder.status;
    }

    public int getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s",
                taskId, title,
                description.isEmpty() ? "(no description)" : description,
                status);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Task)) {
            return false;
        }
        Task task = (Task) other;
        return taskId == task.taskId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskId);
    }

    // ------------------------------------------------------------------ //
    //  Builder
    // ------------------------------------------------------------------ //

    public static final class TaskBuilder {
        private int taskId;
        private String title;
        private String description = "";
        private TaskStatus status = TaskStatus.PENDING;

        public TaskBuilder taskId(int id) {
            this.taskId = id;
            return this;
        }

        public TaskBuilder title(String taskTitle) {
            this.title = taskTitle;
            return this;
        }

        public TaskBuilder description(String taskDescription) {
            this.description = taskDescription == null ? "" : taskDescription;
            return this;
        }

        public TaskBuilder status(TaskStatus taskStatus) {
            this.status = taskStatus;
            return this;
        }

        public Task build() {
            return new Task(this);
        }
    }
}
