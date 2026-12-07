package com.example.taskmanagement.task.dto.response;

import com.example.taskmanagement.task.model.TaskStatus;
import com.example.taskmanagement.task.model.TaskPriority;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(

        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate,
        Long userId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
