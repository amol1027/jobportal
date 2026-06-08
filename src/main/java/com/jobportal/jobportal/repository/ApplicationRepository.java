package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.model.Application;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUserIdOrderByAppliedAtDesc(Long userId);

    List<Application> findByJobProviderIdOrderByAppliedAtDesc(Long providerId);

    List<Application> findByJobIdOrderByAppliedAtDesc(Long jobId);

    Optional<Application> findByUserIdAndJobId(Long userId, Long jobId);

    boolean existsByUserIdAndJobId(Long userId, Long jobId);

    void deleteByJobId(Long jobId);
}
