package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.JobRequest;
import com.jobportal.jobportal.exception.ResourceNotFoundException;
import com.jobportal.jobportal.model.Job;
import com.jobportal.jobportal.model.Role;
import com.jobportal.jobportal.model.User;
import com.jobportal.jobportal.repository.ApplicationRepository;
import com.jobportal.jobportal.repository.JobRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final UserService userService;

    public JobService(JobRepository jobRepository, ApplicationRepository applicationRepository, UserService userService) {
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.userService = userService;
    }

    public List<Job> findAll() {
        return jobRepository.findAllByOrderByDeadlineAsc();
    }

    public List<Job> findProviderJobs(Long providerId) {
        return jobRepository.findByProviderIdOrderByDeadlineAsc(providerId);
    }

    public Job getById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
    }

    public Job create(JobRequest request, Long providerId) {
        User provider = userService.getById(providerId);
        if (provider.getRole() != Role.JOB_PROVIDER) {
            throw new ResourceNotFoundException("Provider not found");
        }
        Job job = new Job();
        copy(request, job);
        job.setProvider(provider);
        return jobRepository.save(job);
    }

    @Transactional
    public Job update(Long id, JobRequest request, Long providerId) {
        Job job = getById(id);
        if (!job.getProvider().getId().equals(providerId)) {
            throw new ResourceNotFoundException("Job not found for this provider");
        }
        copy(request, job);
        return job;
    }

    @Transactional
    public void delete(Long id, Long providerId) {
        Job job = getById(id);
        if (!job.getProvider().getId().equals(providerId)) {
            throw new ResourceNotFoundException("Job not found for this provider");
        }
        applicationRepository.deleteByJobId(id);
        jobRepository.delete(job);
    }

    private void copy(JobRequest request, Job job) {
        job.setCompanyName(request.companyName());
        job.setJobTitle(request.jobTitle());
        job.setSalary(request.salary());
        job.setLocation(request.location());
        job.setSkills(request.skills());
        job.setEligibility(request.eligibility());
        job.setDescription(request.description());
        job.setDeadline(request.deadline());
    }
}
