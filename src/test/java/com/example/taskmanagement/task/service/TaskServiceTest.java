package com.example.taskmanagement.task.service;

import com.example.taskmanagement.task.dto.request.CreateTaskRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskPriorityRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskStatusRequest;
import com.example.taskmanagement.task.dto.response.TaskResponse;
import com.example.taskmanagement.task.exception.TaskNotFoundException;
import com.example.taskmanagement.task.mapper.TaskMapper;
import com.example.taskmanagement.task.model.Task;
import com.example.taskmanagement.task.model.TaskPriority;
import com.example.taskmanagement.task.model.TaskStatus;
import com.example.taskmanagement.task.repository.TaskRepository;
import com.example.taskmanagement.user.model.User;
import com.example.taskmanagement.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserService userService;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository, new TaskMapper(), userService);
    }

    @Test
    void createTaskAppliesDefaultStatusAndPriority() {
        User owner = new User();
        owner.setName("Alex Morgan");
        owner.setEmail("alex@example.com");

        CreateTaskRequest request = new CreateTaskRequest(
                "Prepare sprint board",
                "Organize backlog items",
                null,
                LocalDate.of(2026, 12, 20),
                1L
        );

        when(userService.findUserEntity(1L)).thenReturn(owner);
        when(taskRepository.saveAndFlush(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.createTask(request);

        assertThat(response.title()).isEqualTo("Prepare sprint board");
        assertThat(response.status()).isEqualTo(TaskStatus.PENDING);
        assertThat(response.priority()).isEqualTo(TaskPriority.MEDIUM);
        assertThat(response.dueDate()).isEqualTo(LocalDate.of(2026, 12, 20));
    }

    @Test
    void updateStatusTransitionsTaskStatus() {
        User owner = new User();
        Task task = new Task();
        task.setTitle("Ship release notes");
        task.setUser(owner);

        when(taskRepository.findById(4L)).thenReturn(Optional.of(task));
        when(taskRepository.saveAndFlush(task)).thenReturn(task);

        TaskResponse response = taskService.updateStatus(4L, new UpdateTaskStatusRequest(TaskStatus.COMPLETED));

        assertThat(response.status()).isEqualTo(TaskStatus.COMPLETED);
    }

    @Test
    void updatePriorityChangesTaskPriority() {
        User owner = new User();
        Task task = new Task();
        task.setTitle("Audit database indexes");
        task.setUser(owner);

        when(taskRepository.findById(8L)).thenReturn(Optional.of(task));
        when(taskRepository.saveAndFlush(task)).thenReturn(task);

        TaskResponse response = taskService.updatePriority(8L, new UpdateTaskPriorityRequest(TaskPriority.HIGH));

        assertThat(response.priority()).isEqualTo(TaskPriority.HIGH);
    }

    @Test
    void deleteTaskThrowsWhenMissing() {
        when(taskRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.deleteTask(404L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("404");

        verify(taskRepository).findById(404L);
    }
}
