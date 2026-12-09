package com.example.taskmanagement.task.exception;

public class DuplicateTaskException extends RuntimeException {

    public DuplicateTaskException(String title, Long userId) {
        super("Task already exists with title: " + title + " for user ID: " + userId);
    }
}
