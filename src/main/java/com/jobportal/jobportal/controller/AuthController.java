package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.config.AuthSession;
import com.jobportal.jobportal.dto.ApiMessage;
import com.jobportal.jobportal.dto.LoginRequest;
import com.jobportal.jobportal.dto.UserRegistrationRequest;
import com.jobportal.jobportal.dto.UserResponse;
import com.jobportal.jobportal.model.User;
import com.jobportal.jobportal.service.AuthService;
import com.jobportal.jobportal.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody UserRegistrationRequest request) {
        return UserResponse.from(userService.register(request));
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        return UserResponse.from(authService.login(request, session));
    }

    @PostMapping("/logout")
    public ApiMessage logout(HttpSession session) {
        session.invalidate();
        return new ApiMessage("Logged out successfully");
    }

    @GetMapping("/me")
    public UserResponse me(HttpSession session) {
        Long userId = AuthSession.requireUserId(session);
        User user = userService.getById(userId);
        return UserResponse.from(user);
    }
}
