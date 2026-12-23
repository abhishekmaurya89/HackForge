package com.backend.hackforge.dto.response;


import java.time.LocalDateTime;

public record EvaluationView(
        Long id,
        Long submissionId,
        Integer implementationScore,
        Integer designScore,
        Integer impactScore,
        Integer totalScore,
        String feedback,
        LocalDateTime evaluatedAt

) {
}
