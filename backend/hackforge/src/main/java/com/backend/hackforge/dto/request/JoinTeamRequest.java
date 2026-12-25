package com.backend.hackforge.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record JoinTeamRequest(
        @NotNull @Positive Long hackathonId,
        @NotBlank String inviteCode
) {
}
