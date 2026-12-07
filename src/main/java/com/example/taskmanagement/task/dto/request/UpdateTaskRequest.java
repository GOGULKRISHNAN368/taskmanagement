package com.example.taskmanagement.task.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UpdateTaskRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 150)
        String title,

        @Size(max = 1000)
        String description,

        LocalDate dueDate

) {
}
