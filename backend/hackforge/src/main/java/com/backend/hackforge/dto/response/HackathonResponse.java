package com.backend.hackforge.dto.response;

import java.time.LocalDateTime;

public record HackathonResponse(
        Long id,
        String title,
        String theme,
        String description,
        String problemStatement,
        String expectedOutcome,
        Integer maxTeamSize,
        LocalDateTime registrationDeadline,
        LocalDateTime startDate,
        LocalDateTime endDate,
        boolean registrationOpen,
        boolean resultPublished
) {
}
