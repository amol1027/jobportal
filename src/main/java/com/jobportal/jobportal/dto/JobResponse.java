package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.Job;
import java.time.LocalDate;

public record JobResponse(
        Long id,
        String companyName,
        String jobTitle,
        String salary,
        String location,
        String skills,
        String eligibility,
        String description,
        LocalDate deadline,
        Long providerId,
        String providerName) {
    public static JobResponse from(Job job) {
        return new JobResponse(
                job.getId(),
                job.getCompanyName(),
                job.getJobTitle(),
                job.getSalary(),
                job.getLocation(),
                job.getSkills(),
                job.getEligibility(),
                job.getDescription(),
                job.getDeadline(),
                job.getProvider().getId(),
                job.getProvider().getName());
    }
}
