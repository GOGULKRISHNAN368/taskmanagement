package com.example.taskmanagement.common.exception;

import com.example.taskmanagement.user.exception.UserNotFoundException;
import com.example.taskmanagement.user.exception.UserAlreadyExistsException;
import com.example.taskmanagement.user.exception.UserHasTasksException;
import com.example.taskmanagement.task.exception.DuplicateTaskException;
import com.example.taskmanagement.task.exception.InvalidDueDateException;
import com.example.taskmanagement.task.exception.TaskNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1. User Not Found
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(

            UserNotFoundException exception,
            HttpServletRequest request

    ) {

        log.warn("User not found: {}", exception.getMessage());

        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                Map.of()
        );
    }

    // 2. Task Not Found
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTaskNotFound(

            TaskNotFoundException exception,
            HttpServletRequest request

    ) {

        log.warn("Task not found: {}", exception.getMessage());

        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                Map.of()
        );
    }

    // 3. Duplicate User
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateUser(

            UserAlreadyExistsException exception,
            HttpServletRequest request

    ) {

        log.warn("Duplicate user request: {}", exception.getMessage());

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                Map.of()
        );
    }

    // User still owns tasks
    @ExceptionHandler(UserHasTasksException.class)
    public ResponseEntity<ErrorResponse> handleUserHasTasks(

            UserHasTasksException exception,
            HttpServletRequest request

    ) {

        log.warn("User deletion rejected: {}", exception.getMessage());

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                Map.of()
        );
    }

    // Duplicate task for the same user
    @ExceptionHandler(DuplicateTaskException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateTask(

            DuplicateTaskException exception,
            HttpServletRequest request

    ) {

        log.warn("Duplicate task request: {}", exception.getMessage());

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                Map.of()
        );
    }

    // 4. DTO Validation Errors
    @ExceptionHandler(InvalidDueDateException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDueDate(

            InvalidDueDateException exception,
            HttpServletRequest request

    ) {

        log.warn("Invalid task due date: {}", exception.getMessage());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                request.getRequestURI(),
                Map.of()
        );
    }

    // 5. DTO Validation Errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(

            MethodArgumentNotValidException exception,
            HttpServletRequest request

    ) {

        Map<String, String> errors = new HashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> {

                    errors.put(
                            error.getField(),
                            error.getDefaultMessage()
                    );
                });

        log.warn(
                "Request validation failed for {}: {}",
                request.getRequestURI(),
                errors
        );

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request.getRequestURI(),
                errors
        );
    }

    // 6. Invalid JSON or Invalid Enum
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(

            HttpMessageNotReadableException exception,
            HttpServletRequest request

    ) {

        log.warn(
                "Invalid request body or field value for {}",
                request.getRequestURI()
        );

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid request body or field value",
                request.getRequestURI(),
                Map.of()
        );
    }

    // 7. Invalid URL Parameter
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleInvalidParameter(

            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request

    ) {

        log.warn(
                "Invalid request parameter '{}' for {}",
                exception.getName(),
                request.getRequestURI()
        );

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid parameter: " + exception.getName(),
                request.getRequestURI(),
                Map.of()
        );
    }

    // 8. Database Constraint Violation
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseConflict(

            DataIntegrityViolationException exception,
            HttpServletRequest request

    ) {

        // Constraint conflicts are expected business outcomes, so they are
        // recorded without a stack trace while retaining the existing 409.
        log.warn(
                "Database constraint violation for {}",
                request.getRequestURI()
        );

        return buildResponse(
                HttpStatus.CONFLICT,
                "Operation violates a database constraint",
                request.getRequestURI(),
                Map.of()
        );
    }

    // 9. Unknown route or static resource
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(

            NoResourceFoundException exception,
            HttpServletRequest request

    ) {

        log.warn("Resource not found: {}", request.getRequestURI());

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Resource not found",
                request.getRequestURI(),
                Map.of()
        );
    }

    // 10. Unexpected database failure
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedDatabaseException(

            DataAccessException exception,
            HttpServletRequest request

    ) {

        log.error("Unexpected database exception occurred", exception);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected database error occurred",
                request.getRequestURI(),
                Map.of()
        );
    }

    // 11. Unexpected application failure
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(

            Exception exception,
            HttpServletRequest request

    ) {

        log.error("Unexpected exception occurred", exception);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred",
                request.getRequestURI(),
                Map.of()
        );
    }

    // Common method to create error response
    private ResponseEntity<ErrorResponse> buildResponse(

            HttpStatus status,
            String message,
            String path,
            Map<String, String> errors

    ) {

        ErrorResponse response = new ErrorResponse(

                LocalDateTime.now(),
                status.value(),
                message,
                path,
                errors

        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}
