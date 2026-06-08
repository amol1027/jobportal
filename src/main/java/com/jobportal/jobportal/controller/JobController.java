package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.config.AuthSession;
import com.jobportal.jobportal.dto.ApiMessage;
import com.jobportal.jobportal.dto.JobRequest;
import com.jobportal.jobportal.dto.JobResponse;
import com.jobportal.jobportal.model.Role;
import com.jobportal.jobportal.service.JobService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public List<JobResponse> allJobs() {
        return jobService.findAll().stream().map(JobResponse::from).toList();
    }

    @GetMapping("/{id}")
    public JobResponse job(@PathVariable Long id) {
        return JobResponse.from(jobService.getById(id));
    }

    @GetMapping("/provider/mine")
    public List<JobResponse> myJobs(HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_PROVIDER);
        Long providerId = AuthSession.requireUserId(session);
        return jobService.findProviderJobs(providerId).stream().map(JobResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@Valid @RequestBody JobRequest request, HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_PROVIDER);
        Long providerId = AuthSession.requireUserId(session);
        return JobResponse.from(jobService.create(request, providerId));
    }

    @PutMapping("/{id}")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request, HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_PROVIDER);
        Long providerId = AuthSession.requireUserId(session);
        return JobResponse.from(jobService.update(id, request, providerId));
    }

    @DeleteMapping("/{id}")
    public ApiMessage delete(@PathVariable Long id, HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_PROVIDER);
        Long providerId = AuthSession.requireUserId(session);
        jobService.delete(id, providerId);
        return new ApiMessage("Job deleted successfully");
    }
}
