package com.jobportal.jobportal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.jobportal.jobportal.repository.ApplicationRepository;
import com.jobportal.jobportal.repository.InterviewResourceRepository;
import com.jobportal.jobportal.repository.JobRepository;
import com.jobportal.jobportal.repository.MockQuestionRepository;
import com.jobportal.jobportal.repository.ResumeRepository;
import com.jobportal.jobportal.repository.UserRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = WebEnvironment.MOCK)
@AutoConfigureMockMvc
class JobPortalIntegrationTests {

    private static final Path TEST_UPLOAD_ROOT = createUploadRoot();

    @DynamicPropertySource
    static void uploadProperties(DynamicPropertyRegistry registry) {
        registry.add("app.upload.resume-dir", () -> TEST_UPLOAD_ROOT.resolve("resumes").toString());
        registry.add("app.upload.resource-dir", () -> TEST_UPLOAD_ROOT.resolve("resources").toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private InterviewResourceRepository interviewResourceRepository;

    @Autowired
    private MockQuestionRepository mockQuestionRepository;

    private final List<Long> applicationIds = new ArrayList<>();
    private final List<Long> jobIds = new ArrayList<>();
    private final List<Long> resumeIds = new ArrayList<>();
    private final List<Long> resourceIds = new ArrayList<>();
    private final List<Long> questionIds = new ArrayList<>();
    private final List<Long> userIds = new ArrayList<>();

    @AfterEach
    void cleanupCreatedData() {
        deleteById(applicationRepository, applicationIds);
        deleteById(jobRepository, jobIds);
        deleteById(resumeRepository, resumeIds);
        deleteById(interviewResourceRepository, resourceIds);
        deleteById(mockQuestionRepository, questionIds);
        deleteById(userRepository, userIds);
    }

    @Test
    void jobSeekerCanApplyAndProviderCanReviewApplication() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String providerEmail = "provider-" + suffix + "@example.test";
        String seekerEmail = "seeker-" + suffix + "@example.test";

        Long providerId = register("Acme Hiring " + suffix, providerEmail, "JOB_PROVIDER");
        Long seekerId = register("Jane Candidate " + suffix, seekerEmail, "JOB_SEEKER");
        userIds.add(seekerId);
        userIds.add(providerId);

        MockHttpSession providerSession = login(providerEmail, "JOB_PROVIDER");
        MockHttpSession seekerSession = login(seekerEmail, "JOB_SEEKER");

        Long jobId = createJob(providerSession, "Junior Java Developer", "Pune", "Java, Spring Boot");
        jobIds.add(jobId);

        mockMvc.perform(get("/api/jobs/{id}", jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobTitle").value("Junior Java Developer"));

        mockMvc.perform(put("/api/jobs/{id}", jobId)
                        .session(providerSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName":"Acme Hiring",
                                  "jobTitle":"Java Developer",
                                  "salary":"6 LPA",
                                  "location":"Mumbai",
                                  "skills":"Java, Spring Boot, MySQL",
                                  "eligibility":"BCA, MCA, BE, or BTech",
                                  "description":"Build and maintain Spring Boot applications",
                                  "deadline":"%s"
                                }
                                """.formatted(LocalDate.now().plusDays(45))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobTitle").value("Java Developer"))
                .andExpect(jsonPath("$.location").value("Mumbai"));

        Long resumeId = uploadResume(seekerSession);
        resumeIds.add(resumeId);

        MvcResult applyResult = mockMvc.perform(post("/api/applications/apply/{jobId}", jobId)
                        .session(seekerSession))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jobId").value(jobId))
                .andExpect(jsonPath("$.resumeId").value(resumeId))
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andReturn();
        Long applicationId = readLong(applyResult, "$.id");
        applicationIds.add(applicationId);

        mockMvc.perform(post("/api/applications/apply/{jobId}", jobId).session(seekerSession))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("You have already applied for this job"));

        mockMvc.perform(get("/api/applications/provider").session(providerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].applicantEmail").value(seekerEmail))
                .andExpect(jsonPath("$[0].resumeFileName").value("resume.pdf"));

        mockMvc.perform(put("/api/applications/{id}/status", applicationId)
                        .session(providerSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHORTLISTED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHORTLISTED"));

        mockMvc.perform(delete("/api/jobs/{id}", jobId).session(providerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Job deleted successfully"));
        jobIds.remove(jobId);
        applicationIds.remove(applicationId);
    }

    @Test
    void subjectExpertCanPublishQuestionsAndResourcesForJobSeekers() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String expertEmail = "expert-" + suffix + "@example.test";
        String seekerEmail = "resource-seeker-" + suffix + "@example.test";

        Long expertId = register("Expert " + suffix, expertEmail, "SUBJECT_EXPERT");
        Long seekerId = register("Resource Seeker " + suffix, seekerEmail, "JOB_SEEKER");
        userIds.add(seekerId);
        userIds.add(expertId);

        MockHttpSession expertSession = login(expertEmail, "SUBJECT_EXPERT");
        MockHttpSession seekerSession = login(seekerEmail, "JOB_SEEKER");
        String subject = "Spring-" + suffix;

        MvcResult questionResult = mockMvc.perform(post("/api/mock-questions")
                        .session(expertSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "subject":"%s",
                                  "question":"Which annotation starts a Spring Boot app?",
                                  "optionA":"@SpringBootApplication",
                                  "optionB":"@Entity",
                                  "optionC":"@ControllerAdvice",
                                  "optionD":"@RepositoryRest",
                                  "correctAnswer":"A"
                                }
                                """.formatted(subject)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correctAnswer").value("A"))
                .andReturn();
        questionIds.add(readLong(questionResult, "$.id"));

        MvcResult resourceResult = mockMvc.perform(post("/api/interview-resources")
                        .session(expertSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Spring Interview Video",
                                  "type":"YOUTUBE",
                                  "link":"https://youtube.com/watch?v=test"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uploadedBy").value(expertId))
                .andReturn();
        resourceIds.add(readLong(resourceResult, "$.id"));

        MvcResult pdfResult = mockMvc.perform(multipart("/api/interview-resources/upload")
                        .file(new MockMultipartFile("file", "guide.pdf", "application/pdf", "pdf-data".getBytes()))
                        .param("title", "Spring PDF Guide")
                        .session(expertSession))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("PDF"))
                .andReturn();
        resourceIds.add(readLong(pdfResult, "$.id"));

        mockMvc.perform(get("/api/mock-questions")
                        .param("subject", subject)
                        .session(seekerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject").value(subject));

        mockMvc.perform(get("/api/interview-resources")
                        .param("type", "PDF")
                        .session(seekerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("PDF"));
    }

    @Test
    void protectedEndpointsRejectMissingOrWrongRoles() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String seekerEmail = "role-seeker-" + suffix + "@example.test";
        Long seekerId = register("Role Seeker " + suffix, seekerEmail, "JOB_SEEKER");
        userIds.add(seekerId);
        MockHttpSession seekerSession = login(seekerEmail, "JOB_SEEKER");

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Please login to continue"));

        mockMvc.perform(post("/api/jobs")
                        .session(seekerSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName":"Denied",
                                  "jobTitle":"Denied",
                                  "salary":"1 LPA",
                                  "location":"Remote",
                                  "skills":"Java",
                                  "eligibility":"Any",
                                  "description":"Should not create",
                                  "deadline":"%s"
                                }
                                """.formatted(LocalDate.now().plusDays(10))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Access denied for this role"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"",
                                  "email":"not-an-email",
                                  "password":"short",
                                  "role":null,
                                  "phone":"123"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    private Long register(String name, String email, String role) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"%s",
                                  "email":"%s",
                                  "password":"Password123",
                                  "role":"%s",
                                  "phone":"9876543210"
                                }
                                """.formatted(name, email, role)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andReturn();
        return readLong(result, "$.id");
    }

    private MockHttpSession login(String email, String role) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email":"%s",
                                  "password":"Password123",
                                  "role":"%s"
                                }
                                """.formatted(email, role)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value(role))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private Long createJob(MockHttpSession session, String title, String location, String skills) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/jobs")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName":"Acme Hiring",
                                  "jobTitle":"%s",
                                  "salary":"5 LPA",
                                  "location":"%s",
                                  "skills":"%s",
                                  "eligibility":"BCA, MCA, BE, or BTech",
                                  "description":"Build and maintain Spring Boot applications",
                                  "deadline":"%s"
                                }
                                """.formatted(title, location, skills, LocalDate.now().plusDays(30))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jobTitle").value(title))
                .andReturn();
        return readLong(result, "$.id");
    }

    private Long uploadResume(MockHttpSession session) throws Exception {
        MvcResult result = mockMvc.perform(multipart("/api/resumes/upload")
                        .file(new MockMultipartFile("file", "resume.pdf", "application/pdf", "resume-data".getBytes()))
                        .session(session))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("resume.pdf"))
                .andReturn();
        return readLong(result, "$.id");
    }

    private Long readLong(MvcResult result, String path) throws Exception {
        Number value = JsonPath.read(result.getResponse().getContentAsString(), path);
        return value.longValue();
    }

    private static Path createUploadRoot() {
        try {
            return Files.createTempDirectory("jobportal-integration-uploads");
        } catch (IOException ex) {
            throw new IllegalStateException("Could not create integration upload directory", ex);
        }
    }

    private static <T> void deleteById(org.springframework.data.jpa.repository.JpaRepository<T, Long> repository, List<Long> ids) {
        for (Long id : List.copyOf(ids)) {
            if (repository.existsById(id)) {
                repository.deleteById(id);
            }
        }
        ids.clear();
    }
}
