package com.jobportal.jobportal.service;

import com.jobportal.jobportal.exception.BadRequestException;
import com.jobportal.jobportal.model.Application;
import com.jobportal.jobportal.model.ApplicationStatus;
import com.jobportal.jobportal.model.Job;
import com.jobportal.jobportal.model.User;
import com.jobportal.jobportal.repository.ApplicationRepository;
import com.jobportal.jobportal.repository.ResumeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ResumeRepository resumeRepository;
    private final UserService userService;
    private final JobService jobService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            ResumeRepository resumeRepository,
            UserService userService,
            JobService jobService) {
        this.applicationRepository = applicationRepository;
        this.resumeRepository = resumeRepository;
        this.userService = userService;
        this.jobService = jobService;
    }

    public Application apply(Long userId, Long jobId) {
        if (applicationRepository.existsByUserIdAndJobId(userId, jobId)) {
            throw new BadRequestException("You have already applied for this job");
        }
        User user = userService.getById(userId);
        Job job = jobService.getById(jobId);
        Application application = new Application();
        application.setUser(user);
        application.setJob(job);
        resumeRepository.findFirstByUserIdOrderByUploadedAtDesc(userId).ifPresent(application::setResume);
        return applicationRepository.save(application);
    }

    public List<Application> findUserApplications(Long userId) {
        return applicationRepository.findByUserIdOrderByAppliedAtDesc(userId);
    }

    public List<Application> findProviderApplicants(Long providerId) {
        return applicationRepository.findByJobProviderIdOrderByAppliedAtDesc(providerId);
    }

    public List<Application> findApplicantsForJob(Long jobId) {
        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId);
    }

    @Transactional
    public Application updateStatus(Long applicationId, Long providerId, ApplicationStatus status) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BadRequestException("Application not found"));
        if (!application.getJob().getProvider().getId().equals(providerId)) {
            throw new BadRequestException("Application not found for this provider");
        }
        application.setStatus(status);
        return application;
    }
}
