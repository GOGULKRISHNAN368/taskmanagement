package com.example.taskmanagement.user.service;

import com.example.taskmanagement.user.model.User;

import com.example.taskmanagement.user.dto.request.CreateUserRequest;
import com.example.taskmanagement.user.dto.request.UpdateUserRequest;
import com.example.taskmanagement.user.dto.response.UserResponse;

import com.example.taskmanagement.user.mapper.UserMapper;
import com.example.taskmanagement.user.repository.UserRepository;
import com.example.taskmanagement.task.repository.TaskRepository;

import com.example.taskmanagement.user.exception.UserNotFoundException;
import com.example.taskmanagement.user.exception.UserAlreadyExistsException;
import com.example.taskmanagement.user.exception.UserHasTasksException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // Constructor Dependency Injection
    public UserService(
            UserRepository userRepository,
            TaskRepository taskRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {

        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. Create User
    @Transactional
    public UserResponse createUser(
            CreateUserRequest request
    ) {

        // Check duplicate email
        if (userRepository.existsByEmail(request.email())) {

            throw new UserAlreadyExistsException(
                    request.email()
            );
        }

        // DTO to Entity
        User user = userMapper.toEntity(request);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        // Save Entity
        User savedUser = userRepository.saveAndFlush(user);

        // Entity to Response DTO
        return userMapper.toResponse(savedUser);
    }

    // 2. Get All Users
    public List<UserResponse> getAllUsers() {

        List<User> users = userRepository.findAll();

        List<UserResponse> responses = new ArrayList<>();

        for (User user : users) {

            responses.add(
                    userMapper.toResponse(user)
            );
        }

        return responses;
    }

    // 3. Get User By ID
    public UserResponse getUserById(Long id) {

        User user = findUserEntity(id);

        return userMapper.toResponse(user);
    }

    // 4. Update User
    @Transactional
    public UserResponse updateUser(
            Long id,
            UpdateUserRequest request
    ) {

        User user = findUserEntity(id);

        // Check whether another user has this email
        if (userRepository.existsByEmailAndIdNot(
                request.email(), id
        )) {

            throw new UserAlreadyExistsException(
                    request.email()
            );
        }

        // Update existing entity
        userMapper.updateEntity(request, user);

        User updatedUser =
                userRepository.saveAndFlush(user);

        return userMapper.toResponse(updatedUser);
    }

    // 5. Delete User
    @Transactional
    public void deleteUser(Long id) {

        User user = findUserEntity(id);

        if (taskRepository.existsByUser_Id(id)) {
            throw new UserHasTasksException(id);
        }

        userRepository.delete(user);

        userRepository.flush();
    }

    // Reusable method for finding User Entity
    public User findUserEntity(Long id) {

        return userRepository.findById(id)
                .orElseThrow(
                    () -> new UserNotFoundException(id)
                );
    }
}
