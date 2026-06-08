package com.jobportal.jobportal.config;

import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    private final Path resumePath;
    private final Path resourcePath;

    public StaticResourceConfig(
            @Value("${app.upload.resume-dir:uploads/resumes}") String resumeDir,
            @Value("${app.upload.resource-dir:uploads/resources}") String resourceDir) {
        this.resumePath = Path.of(resumeDir).toAbsolutePath().normalize();
        this.resourcePath = Path.of(resourceDir).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/resumes/**")
                .addResourceLocations(resumePath.toUri().toString() + "/");
        registry.addResourceHandler("/uploads/resources/**")
                .addResourceLocations(resourcePath.toUri().toString() + "/");
    }
}
