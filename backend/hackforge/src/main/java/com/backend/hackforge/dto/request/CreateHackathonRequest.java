package com.backend.hackforge.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Set;

public record CreateHackathonRequest(
        @NotBlank @Size(max = 255)String title,
        @NotBlank @Size(max = 255) String theme,
        @Size(max = 2000) String description,
        @NotNull @Positive Integer maxTeamSize,
        @NotNull LocalDateTime registrationDeadline,
        @NotNull LocalDateTime startDate,
        @NotNull LocalDateTime milestoneOneDeadLine,
        @NotNull LocalDateTime milestoneTwoDeadLine,
        @NotNull LocalDateTime endDate,
        Set<@NotNull  @Positive Long> judgeIds
        ) {
}
