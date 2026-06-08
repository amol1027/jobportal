package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.MockQuestionRequest;
import com.jobportal.jobportal.model.MockQuestion;
import com.jobportal.jobportal.repository.MockQuestionRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MockQuestionService {

    private final MockQuestionRepository mockQuestionRepository;

    public MockQuestionService(MockQuestionRepository mockQuestionRepository) {
        this.mockQuestionRepository = mockQuestionRepository;
    }

    public MockQuestion create(MockQuestionRequest request) {
        MockQuestion question = new MockQuestion();
        question.setSubject(request.subject());
        question.setQuestion(request.question());
        question.setOptionA(request.optionA());
        question.setOptionB(request.optionB());
        question.setOptionC(request.optionC());
        question.setOptionD(request.optionD());
        question.setCorrectAnswer(request.correctAnswer());
        return mockQuestionRepository.save(question);
    }

    public List<MockQuestion> findAll(String subject) {
        if (subject == null || subject.isBlank()) {
            return mockQuestionRepository.findAllByOrderByIdDesc();
        }
        return mockQuestionRepository.findBySubjectIgnoreCaseOrderByIdDesc(subject);
    }
}
