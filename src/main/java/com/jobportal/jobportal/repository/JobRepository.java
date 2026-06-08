package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.model.Job;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByProviderIdOrderByDeadlineAsc(Long providerId);

    List<Job> findAllByOrderByDeadlineAsc();
}
