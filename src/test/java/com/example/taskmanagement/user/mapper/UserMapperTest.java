package com.example.taskmanagement.user.mapper;

import com.example.taskmanagement.user.dto.request.CreateUserRequest;
import com.example.taskmanagement.user.dto.response.UserResponse;
import com.example.taskmanagement.user.model.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private final UserMapper mapper = new UserMapper();

    @Test
    void mapsCreateRequestToUserWithoutCopyingPlaintextPassword() {
        CreateUserRequest request = new CreateUserRequest(
                "Gogul Krishnan",
                "gogul@example.com",
                "password123"
        );

        User user = mapper.toEntity(request);

        assertThat(user.getName()).isEqualTo("Gogul Krishnan");
        assertThat(user.getEmail()).isEqualTo("gogul@example.com");
        assertThat(user.getPasswordHash()).isNull();
    }

    @Test
    void mapsUserToResponseWithoutExposingPasswordHash() {
        User user = new User();
        user.setName("Gogul Krishnan");
        user.setEmail("gogul@example.com");
        user.setPasswordHash("$2a$10$alreadyHashedValue");

        UserResponse response = mapper.toResponse(user);

        assertThat(response.name()).isEqualTo("Gogul Krishnan");
        assertThat(response.email()).isEqualTo("gogul@example.com");
        assertThat(response).hasNoNullFieldsOrPropertiesExcept("id");
        assertThat(response.toString()).doesNotContain("alreadyHashedValue");
    }
}
