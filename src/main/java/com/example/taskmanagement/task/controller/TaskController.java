package com.example.taskmanagement.task.controller;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.taskmanagement.task.dto.request.CreateTaskRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskPriorityRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskStatusRequest;
import com.example.taskmanagement.task.dto.response.TaskResponse;
import com.example.taskmanagement.task.model.TaskPriority;
import com.example.taskmanagement.task.model.TaskStatus;
import com.example.taskmanagement.task.service.TaskService;

import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {

        this.taskService = taskService;
    }

    // 1. Create Task
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(

            @Valid @RequestBody CreateTaskRequest request

    ) {

        TaskResponse response =
                taskService.createTask(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get All Tasks
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dueDate

    ) {

        if (dueDate != null) {
            return ResponseEntity.ok(
                    taskService.getTasksByDueDate(dueDate)
            );
        }

        return ResponseEntity.ok(
                taskService.getAllTasks()
        );
    }

    // 3. Get Task By ID
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(

            @PathVariable Long id

    ) {

        return ResponseEntity.ok(
                taskService.getTaskById(id)
        );
    }

    // 4. Get Tasks of a User
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponse>> getTasksByUser(

            @PathVariable Long userId,

            @RequestParam(required = false) TaskStatus status

    ) {

        if (status != null) {

            return ResponseEntity.ok(
                    taskService.getTasksByUserAndStatus(
                            userId, status
                    )
            );
        }

        return ResponseEntity.ok(
                taskService.getTasksByUser(userId)
        );
    }

    // 5. Update Task
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(

            @PathVariable Long id,

            @Valid @RequestBody UpdateTaskRequest request

    ) {

        return ResponseEntity.ok(
                taskService.updateTask(id, request)
        );
    }

    // 6. Update Task Status
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateStatus(

            @PathVariable Long id,

            @Valid @RequestBody UpdateTaskStatusRequest request

    ) {

        return ResponseEntity.ok(
                taskService.updateStatus(id, request)
        );
    }

    // 7. Update Task Priority
    @PatchMapping("/{id}/priority")
    public ResponseEntity<TaskResponse> updatePriority(

            @PathVariable Long id,

            @Valid @RequestBody UpdateTaskPriorityRequest request

    ) {

        return ResponseEntity.ok(
                taskService.updatePriority(id, request)
        );
    }

    // 8. Get Tasks By Status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TaskResponse>> getTasksByStatus(

            @PathVariable TaskStatus status

    ) {

        return ResponseEntity.ok(
                taskService.getTasksByStatus(status)
        );
    }

    // 9. Get Tasks By Priority
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<TaskResponse>> getTasksByPriority(

            @PathVariable TaskPriority priority

    ) {

        return ResponseEntity.ok(
                taskService.getTasksByPriority(priority)
        );
    }

    // 10. Delete Task
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(

            @PathVariable Long id

    ) {

        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }
}
