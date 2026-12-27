package com.backend.hackforge.dto.response;

import com.backend.hackforge.entity.Submission;

import java.time.LocalDateTime;

public record SubmissionView(Long id, Long teamId, String team, String description, String techStack,
                             String githubUrl, String demoUrl, LocalDateTime submittedAt) {
    public static SubmissionView from(Submission submission) {
        return new SubmissionView(
                submission.getId(),
                submission.getTeam().getId(),
                submission.getTeam().getName(),
                submission.getDescription(),
                submission.getTechStack(),
                submission.getGithubUrl(),
                submission.getDemoUrl(),
                submission.getSubmittedAt()
        );
    }
}