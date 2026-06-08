package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.Resume;
import java.time.LocalDateTime;

public record ResumeResponse(Long id, Long userId, String fileName, String filePath, LocalDateTime uploadedAt) {
    public static ResumeResponse from(Resume resume) {
        return new ResumeResponse(
                resume.getId(),
                resume.getUser().getId(),
                resume.getFileName(),
                resume.getFilePath(),
                resume.getUploadedAt());
    }
}
