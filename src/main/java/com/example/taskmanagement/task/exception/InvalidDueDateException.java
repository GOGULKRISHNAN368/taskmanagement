package com.example.taskmanagement.task.exception;

public class InvalidDueDateException extends RuntimeException {

    public InvalidDueDateException() {
        super("Task due date is in the past");
    }
}
