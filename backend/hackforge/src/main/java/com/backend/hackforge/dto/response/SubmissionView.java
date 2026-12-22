package com.backend.hackforge.dto.response;

public record SubmissionView(Long id, String team, com.hackforge.backend.enums.MilestoneType milestoneType,String description, String techStack,String githubUrl, String demoUrl){}