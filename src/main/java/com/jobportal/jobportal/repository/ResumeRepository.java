package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.model.Resume;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByUserIdOrderByUploadedAtDesc(Long userId);

    Optional<Resume> findFirstByUserIdOrderByUploadedAtDesc(Long userId);
}
