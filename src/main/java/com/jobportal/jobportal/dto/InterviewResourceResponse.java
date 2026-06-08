package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.InterviewResource;
import com.jobportal.jobportal.model.ResourceType;

public record InterviewResourceResponse(Long id, String title, ResourceType type, String link, Long uploadedBy, String uploadedByName) {
    public static InterviewResourceResponse from(InterviewResource resource) {
        return new InterviewResourceResponse(
                resource.getId(),
                resource.getTitle(),
                resource.getType(),
                resource.getLink(),
                resource.getUploadedBy().getId(),
                resource.getUploadedBy().getName());
    }
}
