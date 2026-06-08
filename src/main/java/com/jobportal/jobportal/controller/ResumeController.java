package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.config.AuthSession;
import com.jobportal.jobportal.dto.ResumeResponse;
import com.jobportal.jobportal.model.Role;
import com.jobportal.jobportal.service.ResumeService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeResponse upload(@RequestParam("file") MultipartFile file, HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_SEEKER);
        Long userId = AuthSession.requireUserId(session);
        return ResumeResponse.from(resumeService.upload(userId, file));
    }

    @GetMapping("/me")
    public List<ResumeResponse> myResumes(HttpSession session) {
        AuthSession.requireRole(session, Role.JOB_SEEKER);
        Long userId = AuthSession.requireUserId(session);
        return resumeService.findByUser(userId).stream().map(ResumeResponse::from).toList();
    }
}
