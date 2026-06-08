package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.ResourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InterviewResourceRequest(
        @NotBlank String title,
        @NotNull ResourceType type,
        @NotBlank String link) {
}
