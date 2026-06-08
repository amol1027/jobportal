package com.jobportal.jobportal.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record JobRequest(
        @NotBlank String companyName,
        @NotBlank String jobTitle,
        @NotBlank String salary,
        @NotBlank String location,
        @NotBlank String skills,
        @NotBlank String eligibility,
        @NotBlank String description,
        @NotNull @FutureOrPresent LocalDate deadline) {
}
