package com.example.taskmanagement.user.mapper;

import com.example.taskmanagement.user.model.User;
import com.example.taskmanagement.user.dto.request.CreateUserRequest;
import com.example.taskmanagement.user.dto.request.UpdateUserRequest;
import com.example.taskmanagement.user.dto.response.UserResponse;

import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // Request DTO to Entity
    public User toEntity(CreateUserRequest request) {

        User user = new User();

        user.setName(request.name());
        user.setEmail(request.email());

        return user;
    }

    // Update existing Entity
    public void updateEntity(
            UpdateUserRequest request,
            User user
    ) {

        user.setName(request.name());
        user.setEmail(request.email());
    }

    // Entity to Response DTO
    public UserResponse toResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}
