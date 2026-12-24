package com.backend.hackforge.dto.response;

public record TeamRanking(
        Integer rank,
        Long teamId,
        String teamName,
        Double averageScore,
        Long evaluationCount
) {
}
