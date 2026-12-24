package com.backend.hackforge.dto.response;

public record TeamScore(
        Long teamId,
        String teamName,
        Long totalScore,
        Long evaluationCount
) {
}
