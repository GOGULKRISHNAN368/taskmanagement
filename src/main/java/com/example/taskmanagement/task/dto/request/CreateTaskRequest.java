package com.example.taskmanagement.task.dto.request;

import com.example.taskmanagement.task.model.TaskPriority;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateTaskRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 150)
        String title,

        @Size(max = 1000)
        String description,

        TaskPriority priority,

        @NotNull(message = "Due date is required")
        LocalDate dueDate,

        @NotNull(message = "User ID is required")
        @Positive(message = "User ID must be positive")
        Long userId

) {
}
