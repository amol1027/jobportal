package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.model.MockQuestion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MockQuestionRepository extends JpaRepository<MockQuestion, Long> {
    List<MockQuestion> findBySubjectIgnoreCaseOrderByIdDesc(String subject);

    List<MockQuestion> findAllByOrderByIdDesc();
}
