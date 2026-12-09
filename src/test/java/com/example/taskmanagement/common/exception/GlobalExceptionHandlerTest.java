package com.example.taskmanagement.common.exception;

import com.example.taskmanagement.task.exception.TaskNotFoundException;
import com.example.taskmanagement.user.exception.UserAlreadyExistsException;
import com.example.taskmanagement.user.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsUserNotFoundTo404Payload() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/42");

        ResponseEntity<ErrorResponse> response = handler.handleUserNotFound(
                new UserNotFoundException(42L),
                request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(404);
        assertThat(response.getBody().message()).contains("42");
        assertThat(response.getBody().path()).isEqualTo("/api/users/42");
    }

    @Test
    void mapsTaskNotFoundTo404Payload() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/tasks/12");

        ResponseEntity<ErrorResponse> response = handler.handleTaskNotFound(
                new TaskNotFoundException(12L),
                request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).contains("12");
    }

    @Test
    void mapsDuplicateUserAndConstraintViolationTo409Payload() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/users");

        ResponseEntity<ErrorResponse> duplicateResponse = handler.handleDuplicateUser(
                new UserAlreadyExistsException("alex@example.com"),
                request
        );
        ResponseEntity<ErrorResponse> constraintResponse = handler.handleDatabaseConflict(
                new DataIntegrityViolationException("duplicate key"),
                request
        );

        assertThat(duplicateResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(duplicateResponse.getBody()).isNotNull();
        assertThat(duplicateResponse.getBody().message()).contains("alex@example.com");

        assertThat(constraintResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(constraintResponse.getBody()).isNotNull();
        assertThat(constraintResponse.getBody().status()).isEqualTo(409);
    }
}
