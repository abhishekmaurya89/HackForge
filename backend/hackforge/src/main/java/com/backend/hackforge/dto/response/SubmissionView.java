package com.backend.hackforge.dto.response;

public record SubmissionView(Long id, String team, String description, String techStack, String githubUrl, String demoUrl){}