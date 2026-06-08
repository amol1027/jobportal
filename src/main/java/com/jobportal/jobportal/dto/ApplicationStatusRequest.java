package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationStatusRequest(@NotNull ApplicationStatus status) {
}
