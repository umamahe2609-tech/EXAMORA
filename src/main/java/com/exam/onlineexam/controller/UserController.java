package com.exam.onlineexam.controller;

import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.service.UserDetails;
import com.exam.onlineexam.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Register a new student
    @PostMapping("/register")
    public User registerUser(@RequestBody User user) {
        return userService.registerUser(user);
    }

    // Old student login endpoint
    @PostMapping("/login")
    public User loginUser(@RequestBody User user) {
        return userService.loginUser(user);
    }

    // Get student details without exposing passwords
    @GetMapping
    public List<UserDetails> getAllUsers() {

        return userService
                .getAllUsers()
                .stream()
                .map(user ->
                        new UserDetails(
                                user.getId(),
                                user.getName(),
                                user.getEmail(),
                                user.getRole()
                        )
                )
                .collect(Collectors.toList());
    }
}