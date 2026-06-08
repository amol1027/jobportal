package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @Size(min = 8, message = "Password must be at least 8 characters") String password,
        @NotNull Role role,
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must contain exactly 10 digits") String phone) {
}
