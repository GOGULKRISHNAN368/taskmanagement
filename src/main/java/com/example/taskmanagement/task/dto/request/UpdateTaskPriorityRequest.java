package com.example.taskmanagement.task.dto.request;

import com.example.taskmanagement.task.model.TaskPriority;

import jakarta.validation.constraints.NotNull;

public record UpdateTaskPriorityRequest(

        @NotNull(message = "Priority is required")
        TaskPriority priority

) {
}
