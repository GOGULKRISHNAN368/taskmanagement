package com.example.taskmanagement.task.dto.request;

import com.example.taskmanagement.task.model.TaskStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(

        @NotNull(message = "Status is required")
        TaskStatus status

) {
}
