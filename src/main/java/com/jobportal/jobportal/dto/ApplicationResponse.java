package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.Application;
import com.jobportal.jobportal.model.ApplicationStatus;
import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        Long userId,
        String applicantName,
        String applicantEmail,
        Long jobId,
        String jobTitle,
        String companyName,
        Long resumeId,
        String resumeFileName,
        String resumeFilePath,
        LocalDateTime appliedAt,
        ApplicationStatus status) {
    public static ApplicationResponse from(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getUser().getId(),
                application.getUser().getName(),
                application.getUser().getEmail(),
                application.getJob().getId(),
                application.getJob().getJobTitle(),
                application.getJob().getCompanyName(),
                application.getResume() == null ? null : application.getResume().getId(),
                application.getResume() == null ? null : application.getResume().getFileName(),
                application.getResume() == null ? null : application.getResume().getFilePath(),
                application.getAppliedAt(),
                application.getStatus());
    }
}
