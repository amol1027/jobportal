package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.config.AuthSession;
import com.jobportal.jobportal.dto.ApplicationResponse;
import com.jobportal.jobportal.dto.ApplicationStatusRequest;
import com.jobportal.jobportal.model.Role;
import com.jobportal.jobportal.service.ApplicationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/apply/{jobId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(@PathVariable Long jobId, HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_SEEKER);
        Long userId = AuthSession.requireUserId(session);
        return ApplicationResponse.from(applicationService.apply(userId, jobId));
    }

    @GetMapping("/me")
    public List<ApplicationResponse> myApplications(HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_SEEKER);
        Long userId = AuthSession.requireUserId(session);
        return applicationService.findUserApplications(userId).stream().map(ApplicationResponse::from).toList();
    }

    @GetMapping("/provider")
    public List<ApplicationResponse> providerApplicants(HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_PROVIDER);
        Long providerId = AuthSession.requireUserId(session);
        return applicationService.findProviderApplicants(providerId).stream().map(ApplicationResponse::from).toList();
    }

    @GetMapping("/job/{jobId}")
    public List<ApplicationResponse> jobApplicants(@PathVariable Long jobId, HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_PROVIDER);
        return applicationService.findApplicantsForJob(jobId).stream().map(ApplicationResponse::from).toList();
    }

    @PutMapping("/{id}/status")
    public ApplicationResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusRequest request,
            HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_PROVIDER);
        Long providerId = AuthSession.requireUserId(session);
        return ApplicationResponse.from(applicationService.updateStatus(id, providerId, request.status()));
    }
}
