package com.example.taskmanagement.task.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.taskmanagement.task.model.Task;
import com.example.taskmanagement.task.model.TaskPriority;
import com.example.taskmanagement.task.model.TaskStatus;

//SIMPLEJPA REPOSITORY
@Repository
public interface TaskRepository
        extends JpaRepository<Task, Long> {

    // Find tasks belonging to a user
    List<Task> findByUser_Id(Long userId);

    // Check whether a user already has a task with the same title
    boolean existsByUser_IdAndTitle(Long userId, String title);

    // Check for duplicate titles when updating a task
    boolean existsByUser_IdAndTitleAndIdNot(
            Long userId,
            String title,
            Long id
    );

    // Check whether a user has any tasks before deletion
    boolean existsByUser_Id(Long userId);

    // Find tasks by status
    List<Task> findByStatus(TaskStatus status);

    // Find tasks by priority
    List<Task> findByPriority(TaskPriority priority);

    // Find tasks scheduled for a specific day
    List<Task> findByDueDate(LocalDate dueDate);

    // Find user's tasks by status
    List<Task> findByUser_IdAndStatus(
            Long userId,
            TaskStatus status
    );
}
