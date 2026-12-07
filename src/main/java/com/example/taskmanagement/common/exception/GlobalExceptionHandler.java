package com.example.taskmanagement.common.exception;

import com.example.taskmanagement.user.exception.UserNotFoundException;
import com.example.taskmanagement.user.exception.UserAlreadyExistsException;
import com.example.taskmanagement.task.exception.TaskNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. User Not Found
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(

            UserNotFoundException exception,
            HttpServletRequest request

    ) {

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

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                Map.of()
        );
    }

    // 4. DTO Validation Errors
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

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request.getRequestURI(),
                errors
        );
    }

    // 5. Invalid JSON or Invalid Enum
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(

            HttpMessageNotReadableException exception,
            HttpServletRequest request

    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid request body or field value",
                request.getRequestURI(),
                Map.of()
        );
    }

    // 6. Invalid URL Parameter
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleInvalidParameter(

            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request

    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid parameter: " + exception.getName(),
                request.getRequestURI(),
                Map.of()
        );
    }

    // 7. Database Constraint Violation
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseConflict(

            DataIntegrityViolationException exception,
            HttpServletRequest request

    ) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Operation violates a database constraint",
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
