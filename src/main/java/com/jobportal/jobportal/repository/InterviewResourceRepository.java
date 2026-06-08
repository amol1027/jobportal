package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.model.InterviewResource;
import com.jobportal.jobportal.model.ResourceType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewResourceRepository extends JpaRepository<InterviewResource, Long> {
    List<InterviewResource> findByTypeOrderByIdDesc(ResourceType type);

    List<InterviewResource> findAllByOrderByIdDesc();
}
