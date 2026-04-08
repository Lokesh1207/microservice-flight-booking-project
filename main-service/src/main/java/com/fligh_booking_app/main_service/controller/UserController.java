package com.fligh_booking_app.main_service.controller;

import com.fligh_booking_app.main_service.dto.UserRequestDto;
import com.fligh_booking_app.main_service.entity.User;
import com.fligh_booking_app.main_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "Create and retrieve users")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "Create a new user")
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserRequestDto userRequestDto) {
        User user = userService.createUser(userRequestDto);
        return ResponseEntity.ok("User created");
    }

    @Operation(summary = "Get user by ID")
    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUser(id));
    }
}
