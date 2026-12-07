package com.example.taskmanagement.user.controller;

import com.example.taskmanagement.user.dto.request.CreateUserRequest;
import com.example.taskmanagement.user.dto.request.UpdateUserRequest;
import com.example.taskmanagement.user.dto.response.UserResponse;

import com.example.taskmanagement.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {

        this.userService = userService;
    }

    // 1. Create User
    @PostMapping
    public ResponseEntity<UserResponse> createUser(

            @Valid @RequestBody CreateUserRequest request

    ) {

        UserResponse response =
                userService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get All Users
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(
                userService.getAllUsers()
        );
    }

    // 3. Get User By ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(

            @PathVariable Long id

    ) {

        return ResponseEntity.ok(
                userService.getUserById(id)
        );
    }

    // 4. Update User
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(

            @PathVariable Long id,

            @Valid @RequestBody UpdateUserRequest request

    ) {

        return ResponseEntity.ok(
                userService.updateUser(id, request)
        );
    }

    // 5. Delete User
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(

            @PathVariable Long id

    ) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}
