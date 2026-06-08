package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.InterviewResourceRequest;
import com.jobportal.jobportal.model.InterviewResource;
import com.jobportal.jobportal.model.ResourceType;
import com.jobportal.jobportal.model.User;
import com.jobportal.jobportal.repository.InterviewResourceRepository;
import com.jobportal.jobportal.exception.BadRequestException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class InterviewResourceService {

    private final InterviewResourceRepository interviewResourceRepository;
    private final UserService userService;
    private final Path resourceUploadPath;

    public InterviewResourceService(
            InterviewResourceRepository interviewResourceRepository,
            UserService userService,
            @Value("${app.upload.resource-dir:uploads/resources}") String resourceUploadDir) {
        this.interviewResourceRepository = interviewResourceRepository;
        this.userService = userService;
        this.resourceUploadPath = Path.of(resourceUploadDir).toAbsolutePath().normalize();
    }

    public InterviewResource create(InterviewResourceRequest request, Long expertId) {
        User expert = userService.getById(expertId);
        InterviewResource resource = new InterviewResource();
        resource.setTitle(request.title());
        resource.setType(request.type());
        resource.setLink(request.link());
        resource.setUploadedBy(expert);
        return interviewResourceRepository.save(resource);
    }

    public InterviewResource uploadPdf(String title, MultipartFile file, Long expertId) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("PDF file is required");
        }
        String originalName = file.getOriginalFilename() == null ? "resource.pdf" : file.getOriginalFilename();
        if (!originalName.toLowerCase().endsWith(".pdf")) {
            throw new BadRequestException("Only PDF interview resources are allowed");
        }
        try {
            Files.createDirectories(resourceUploadPath);
            String storedName = UUID.randomUUID() + ".pdf";
            Path target = resourceUploadPath.resolve(storedName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            User expert = userService.getById(expertId);
            InterviewResource resource = new InterviewResource();
            resource.setTitle(title == null || title.isBlank() ? originalName : title);
            resource.setType(ResourceType.PDF);
            resource.setLink("/uploads/resources/" + storedName);
            resource.setUploadedBy(expert);
            return interviewResourceRepository.save(resource);
        } catch (IOException ex) {
            throw new BadRequestException("Could not store resource file");
        }
    }

    public List<InterviewResource> findAll(ResourceType type) {
        if (type == null) {
            return interviewResourceRepository.findAllByOrderByIdDesc();
        }
        return interviewResourceRepository.findByTypeOrderByIdDesc(type);
    }
}
