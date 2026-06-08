package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.config.AuthSession;
import com.jobportal.jobportal.dto.InterviewResourceRequest;
import com.jobportal.jobportal.dto.InterviewResourceResponse;
import com.jobportal.jobportal.model.ResourceType;
import com.jobportal.jobportal.model.Role;
import com.jobportal.jobportal.service.InterviewResourceService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/interview-resources")
public class InterviewResourceController {

    private final InterviewResourceService interviewResourceService;

    public InterviewResourceController(InterviewResourceService interviewResourceService) {
        this.interviewResourceService = interviewResourceService;
    }

    @GetMapping
    public List<InterviewResourceResponse> all(@RequestParam(required = false) ResourceType type) {
        return interviewResourceService.findAll(type).stream().map(InterviewResourceResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResourceResponse create(@Valid @RequestBody InterviewResourceRequest request, HttpSession session) {
        AuthSession.requireRole(session, Role.SUBJECT_EXPERT);
        Long expertId = AuthSession.requireUserId(session);
        return InterviewResourceResponse.from(interviewResourceService.create(request, expertId));
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResourceResponse uploadPdf(
            @RequestParam String title,
            @RequestParam("file") MultipartFile file,
            HttpSession session) {
        AuthSession.requireRole(session, Role.SUBJECT_EXPERT);
        Long expertId = AuthSession.requireUserId(session);
        return InterviewResourceResponse.from(interviewResourceService.uploadPdf(title, file, expertId));
    }
}
