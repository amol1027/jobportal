package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.config.AuthSession;
import com.jobportal.jobportal.dto.MockQuestionRequest;
import com.jobportal.jobportal.model.MockQuestion;
import com.jobportal.jobportal.model.Role;
import com.jobportal.jobportal.service.MockQuestionService;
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

@RestController
@RequestMapping("/api/mock-questions")
public class MockQuestionController {

    private final MockQuestionService mockQuestionService;

    public MockQuestionController(MockQuestionService mockQuestionService) {
        this.mockQuestionService = mockQuestionService;
    }

    @GetMapping
    public List<MockQuestion> all(@RequestParam(required = false) String subject) {
        return mockQuestionService.findAll(subject);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MockQuestion create(@Valid @RequestBody MockQuestionRequest request, HttpSession session) {
        AuthSession.requireRole(session, Role.SUBJECT_EXPERT);
        return mockQuestionService.create(request);
    }
}
