package com.example.taskmanagement.task.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.taskmanagement.task.dto.request.CreateTaskRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskPriorityRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskStatusRequest;
import com.example.taskmanagement.task.dto.response.TaskResponse;
import com.example.taskmanagement.task.exception.DuplicateTaskException;
import com.example.taskmanagement.task.exception.InvalidDueDateException;
import com.example.taskmanagement.task.exception.TaskNotFoundException;
import com.example.taskmanagement.task.mapper.TaskMapper;
import com.example.taskmanagement.task.model.Task;
import com.example.taskmanagement.task.model.TaskPriority;
import com.example.taskmanagement.task.model.TaskStatus;
import com.example.taskmanagement.task.repository.TaskRepository;
import com.example.taskmanagement.user.model.User;
import com.example.taskmanagement.user.service.UserService;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final UserService userService;

    // Constructor Dependency Injection
    public TaskService(
            TaskRepository taskRepository,
            TaskMapper taskMapper,
            UserService userService
    ) {

        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.userService = userService;
    }

    // 1. Create Task
    @Transactional
    public TaskResponse createTask(
            CreateTaskRequest request
    ) {

        validateDueDate(request.dueDate());

        // Verify user exists
        User user =
                userService.findUserEntity(request.userId());

        if (taskRepository.existsByUser_IdAndTitle(
                request.userId(), request.title()
        )) {

            throw new DuplicateTaskException(
                    request.title(), request.userId()
            );
        }

        // Convert DTO to Entity
        Task task = taskMapper.toEntity(request, user);

        // Save task
        Task savedTask = taskRepository.saveAndFlush(task);

        // Convert Entity to Response DTO
        return taskMapper.toResponse(savedTask);
    }

    // 2. Get All Tasks
    public List<TaskResponse> getAllTasks() {

        List<Task> tasks = taskRepository.findAll();

        return convertToResponseList(tasks);
    }


    // Get tasks scheduled for a specific day
    public List<TaskResponse> getTasksByDueDate(LocalDate dueDate) {

        List<Task> tasks = taskRepository.findByDueDate(dueDate);

        return convertToResponseList(tasks);
    }

    // 3. Get Task By ID
    public TaskResponse getTaskById(Long id) {

        Task task = findTaskEntity(id);

        return taskMapper.toResponse(task);
    }

    // 4. Get All Tasks of a User
    public List<TaskResponse> getTasksByUser(Long userId) {

        // Verify user exists
        userService.findUserEntity(userId);

        List<Task> tasks =
                taskRepository.findByUser_Id(userId);

        return convertToResponseList(tasks);
    }

    // 5. Update Task
    @Transactional
    public TaskResponse updateTask(
            Long id,
            UpdateTaskRequest request
    ) {

        Task task = findTaskEntity(id);

        validateDueDate(request.dueDate());

        if (taskRepository.existsByUser_IdAndTitleAndIdNot(
                task.getUser().getId(), request.title(), id
        )) {

            throw new DuplicateTaskException(
                    request.title(), task.getUser().getId()
            );
        }

        // Update existing task
        taskMapper.updateEntity(request, task);

        Task updatedTask =
                taskRepository.saveAndFlush(task);

        return taskMapper.toResponse(updatedTask);
    }

    // 6. Update Task Status
    @Transactional
    public TaskResponse updateStatus(
            Long id,
            UpdateTaskStatusRequest request
    ) {

        Task task = findTaskEntity(id);

        task.setStatus(request.status());

        Task updatedTask =
                taskRepository.saveAndFlush(task);

        return taskMapper.toResponse(updatedTask);
    }

    // 7. Update Task Priority
    @Transactional
    public TaskResponse updatePriority(
            Long id,
            UpdateTaskPriorityRequest request
    ) {

        Task task = findTaskEntity(id);

        task.setPriority(request.priority());

        Task updatedTask =
                taskRepository.saveAndFlush(task);

        return taskMapper.toResponse(updatedTask);
    }

    // 8. Filter Tasks By Status
    public List<TaskResponse> getTasksByStatus(
            TaskStatus status
    ) {

        List<Task> tasks =
                taskRepository.findByStatus(status);

        return convertToResponseList(tasks);
    }

    // 9. Filter Tasks By Priority
    public List<TaskResponse> getTasksByPriority(
            TaskPriority priority
    ) {

        List<Task> tasks =
                taskRepository.findByPriority(priority);

        return convertToResponseList(tasks);
    }

    // 10. Filter User's Tasks By Status
    public List<TaskResponse> getTasksByUserAndStatus(
            Long userId,
            TaskStatus status
    ) {

        userService.findUserEntity(userId);

        List<Task> tasks =
                taskRepository.findByUser_IdAndStatus(
                        userId,
                        status
                );

        return convertToResponseList(tasks);
    }

    // 11. Delete Task
    @Transactional
    public void deleteTask(Long id) {

        Task task = findTaskEntity(id);

        taskRepository.delete(task);
    }

    // Reusable method to find Task Entity
    private Task findTaskEntity(Long id) {

        return taskRepository.findById(id)
                .orElseThrow(
                    () -> new TaskNotFoundException(id)
                );
    }

    private void validateDueDate(LocalDate dueDate) {

        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new InvalidDueDateException();
        }
    }

    // Reusable method to convert Entity List into DTO List
    private List<TaskResponse> convertToResponseList(
            List<Task> tasks
    ) {

        List<TaskResponse> responses = new ArrayList<>();

        for (Task task : tasks) {

            responses.add(
                    taskMapper.toResponse(task)
            );
        }

        return responses;
    }
}
