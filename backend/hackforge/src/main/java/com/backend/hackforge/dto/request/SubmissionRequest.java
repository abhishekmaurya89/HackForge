package com.backend.hackforge.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmissionRequest(
        @NotBlank @Size(max = 2000) String description,
        @NotBlank @Size(max = 255) String techStack,
        @NotBlank @Size(max = 255) String githubUrl,
        @NotBlank @Size(max = 255) String demoUrl
) {
}
