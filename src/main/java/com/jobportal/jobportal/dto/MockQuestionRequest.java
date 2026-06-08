package com.jobportal.jobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MockQuestionRequest(
        @NotBlank String subject,
        @NotBlank String question,
        @NotBlank String optionA,
        @NotBlank String optionB,
        @NotBlank String optionC,
        @NotBlank String optionD,
        @Pattern(regexp = "^[ABCD]$", message = "Correct answer must be A, B, C, or D") String correctAnswer) {
}
