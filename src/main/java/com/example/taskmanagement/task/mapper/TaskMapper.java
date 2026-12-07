package com.example.taskmanagement.task.mapper;

import org.springframework.stereotype.Component;

import com.example.taskmanagement.task.dto.request.CreateTaskRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskRequest;
import com.example.taskmanagement.task.dto.response.TaskResponse;
import com.example.taskmanagement.task.model.Task;
import com.example.taskmanagement.user.model.User;

@Component
public class TaskMapper {
    
    // Request DTO to Entity
    public Task toEntity(
            CreateTaskRequest request,
            User user
    ) {
    
        Task task = new Task();

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());

        task.setUser(user);

        if (request.priority() != null) {

            task.setPriority(request.priority());
        }

        return task;
    }
    
    // Update existing Entity
    public void updateEntity(
            UpdateTaskRequest request,
            Task task
    ) {

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());
    }
    
    // Entity to Response DTO
    public TaskResponse toResponse(Task task) {

        return new TaskResponse(

                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getUser().getId(),
                task.getCreatedAt(),
                task.getUpdatedAt()

        );
    }
}

