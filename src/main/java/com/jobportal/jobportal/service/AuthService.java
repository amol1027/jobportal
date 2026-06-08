package com.jobportal.jobportal.service;

import com.jobportal.jobportal.config.AuthSession;
import com.jobportal.jobportal.dto.LoginRequest;
import com.jobportal.jobportal.exception.UnauthorizedException;
import com.jobportal.jobportal.model.User;
import com.jobportal.jobportal.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User login(LoginRequest request, HttpSession session) {
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPassword()) || user.getRole() != request.role()) {
            throw new UnauthorizedException("Invalid email, password, or role");
        }
        session.setAttribute(AuthSession.USER_ID, user.getId());
        session.setAttribute(AuthSession.USER_ROLE, user.getRole());
        return user;
    }
}
