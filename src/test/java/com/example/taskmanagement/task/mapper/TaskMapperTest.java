package com.example.taskmanagement.task.mapper;

import com.example.taskmanagement.task.dto.request.CreateTaskRequest;
import com.example.taskmanagement.task.dto.request.UpdateTaskRequest;
import com.example.taskmanagement.task.model.Task;
import com.example.taskmanagement.task.model.TaskPriority;
import com.example.taskmanagement.task.model.TaskStatus;
import com.example.taskmanagement.user.model.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class TaskMapperTest {

    private final TaskMapper mapper = new TaskMapper();

    @Test
    void mapsCreateRequestAndAppliesTaskDefaults() {
        User user = new User();
        CreateTaskRequest request = new CreateTaskRequest(
                "Prepare project brief",
                "Write the first draft",
                null,
                LocalDate.of(2026, 12, 15),
                7L
        );

        Task task = mapper.toEntity(request, user);

        assertThat(task.getTitle()).isEqualTo("Prepare project brief");
        assertThat(task.getDescription()).isEqualTo("Write the first draft");
        assertThat(task.getDueDate()).isEqualTo(LocalDate.of(2026, 12, 15));
        assertThat(task.getPriority()).isEqualTo(TaskPriority.MEDIUM);
        assertThat(task.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(task.getUser()).isSameAs(user);
    }

    @Test
    void updatesEditableTaskFieldsWithoutChangingWorkflowFields() {
        Task task = new Task();
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setPriority(TaskPriority.HIGH);

        mapper.updateEntity(
                new UpdateTaskRequest(
                        "Updated title",
                        "Updated description",
                        LocalDate.of(2026, 12, 20)
                ),
                task
        );

        assertThat(task.getTitle()).isEqualTo("Updated title");
        assertThat(task.getDescription()).isEqualTo("Updated description");
        assertThat(task.getDueDate()).isEqualTo(LocalDate.of(2026, 12, 20));
        assertThat(task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(task.getPriority()).isEqualTo(TaskPriority.HIGH);
    }
}
