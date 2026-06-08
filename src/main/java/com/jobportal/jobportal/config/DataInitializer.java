package com.jobportal.jobportal.config;

import com.jobportal.jobportal.model.InterviewResource;
import com.jobportal.jobportal.model.Job;
import com.jobportal.jobportal.model.ResourceType;
import com.jobportal.jobportal.model.Role;
import com.jobportal.jobportal.model.User;
import com.jobportal.jobportal.repository.InterviewResourceRepository;
import com.jobportal.jobportal.repository.JobRepository;
import com.jobportal.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private InterviewResourceRepository resourceRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            String defaultPassword = passwordEncoder.encode("password123");

            User provider1 = createUser("Provider One", "provider1@example.com", defaultPassword, Role.JOB_PROVIDER, "1112223333");
            User provider2 = createUser("Provider Two", "provider2@example.com", defaultPassword, Role.JOB_PROVIDER, "4445556666");
            
            User expert1 = createUser("Expert One", "expert1@example.com", defaultPassword, Role.SUBJECT_EXPERT, "7778889999");
            User expert2 = createUser("Expert Two", "expert2@example.com", defaultPassword, Role.SUBJECT_EXPERT, "0001112222");

            List<User> users = Arrays.asList(
                    // Job Seekers
                    createUser("Seeker One", "seeker1@example.com", defaultPassword, Role.JOB_SEEKER, "1234567890"),
                    createUser("Seeker Two", "seeker2@example.com", defaultPassword, Role.JOB_SEEKER, "0987654321"),

                    // Job Providers
                    provider1, provider2,

                    // Subject Experts
                    expert1, expert2
            );

            userRepository.saveAll(users);
            System.out.println("Dummy data initialized with 2 users for each role. Password for all is: password123");

            // Populate Jobs
            if (jobRepository.count() == 0) {
                List<Job> jobs = Arrays.asList(
                        createJob("Tech Corp", "Software Engineer", "$80,000", "New York", "Java, Spring Boot", "B.Tech/BE in CS", "Exciting opportunity for a backend developer.", LocalDate.now().plusDays(30), provider1),
                        createJob("Data Inc", "Data Analyst", "$70,000", "Remote", "SQL, Python", "B.Sc in Stats/Maths", "Looking for a data wizard.", LocalDate.now().plusDays(15), provider1),
                        createJob("Cloudio", "DevOps Engineer", "$90,000", "San Francisco", "AWS, Docker, K8s", "B.Tech with DevOps experience", "Join our fast-paced cloud infrastructure team.", LocalDate.now().plusDays(45), provider2)
                );
                jobRepository.saveAll(jobs);
                System.out.println("Dummy jobs initialized.");
            }

            // Populate Resources
            if (resourceRepository.count() == 0) {
                List<InterviewResource> resources = Arrays.asList(
                        createResource("Java Basics", ResourceType.YOUTUBE, "https://youtube.com/watch?v=123", expert1),
                        createResource("Spring Boot Guide", ResourceType.PDF, "dummy_pdf_link.pdf", expert1),
                        createResource("System Design Patterns", ResourceType.YOUTUBE, "https://youtube.com/watch?v=456", expert2)
                );
                resourceRepository.saveAll(resources);
                System.out.println("Dummy interview resources initialized.");
            }
        }
    }

    private User createUser(String name, String email, String password, Role role, String phone) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);
        user.setPhone(phone);
        return user;
    }

    private Job createJob(String companyName, String jobTitle, String salary, String location, String skills, String eligibility, String description, LocalDate deadline, User provider) {
        Job job = new Job();
        job.setCompanyName(companyName);
        job.setJobTitle(jobTitle);
        job.setSalary(salary);
        job.setLocation(location);
        job.setSkills(skills);
        job.setEligibility(eligibility);
        job.setDescription(description);
        job.setDeadline(deadline);
        job.setProvider(provider);
        return job;
    }

    private InterviewResource createResource(String title, ResourceType type, String link, User uploadedBy) {
        InterviewResource resource = new InterviewResource();
        resource.setTitle(title);
        resource.setType(type);
        resource.setLink(link);
        resource.setUploadedBy(uploadedBy);
        return resource;
    }
}