package com.jobportal.jobportal.service;

import com.jobportal.jobportal.exception.BadRequestException;
import com.jobportal.jobportal.model.Resume;
import com.jobportal.jobportal.model.User;
import com.jobportal.jobportal.repository.ResumeRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx");

    private final ResumeRepository resumeRepository;
    private final UserService userService;
    private final Path uploadPath;

    public ResumeService(
            ResumeRepository resumeRepository,
            UserService userService,
            @Value("${app.upload.resume-dir:uploads/resumes}") String uploadDir) {
        this.resumeRepository = resumeRepository;
        this.userService = userService;
        this.uploadPath = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public Resume upload(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Resume file is required");
        }
        String originalName = file.getOriginalFilename() == null ? "resume" : file.getOriginalFilename();
        String extension = extension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Only PDF, DOC, and DOCX resumes are allowed");
        }
        try {
            Files.createDirectories(uploadPath);
            String storedName = UUID.randomUUID() + "." + extension;
            Path target = uploadPath.resolve(storedName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            User user = userService.getById(userId);
            Resume resume = new Resume();
            resume.setUser(user);
            resume.setFileName(originalName);
            resume.setFilePath("/uploads/resumes/" + storedName);
            return resumeRepository.save(resume);
        } catch (IOException ex) {
            throw new BadRequestException("Could not store resume file");
        }
    }

    public List<Resume> findByUser(Long userId) {
        return resumeRepository.findByUserIdOrderByUploadedAtDesc(userId);
    }

    private String extension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(dot + 1).toLowerCase() : "";
    }
}
