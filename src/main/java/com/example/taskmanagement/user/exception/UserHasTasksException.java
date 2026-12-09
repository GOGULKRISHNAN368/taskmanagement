package com.example.taskmanagement.user.exception;

public class UserHasTasksException extends RuntimeException {

    public UserHasTasksException(Long id) {
        super("Cannot delete user with ID " + id + " because the user has tasks");
    }
}
