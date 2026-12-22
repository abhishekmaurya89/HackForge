package com.backend.hackforge.dto.request;

import jakarta.validation.constraints.NotBlank;

public record JoinTeamRequest(
        @NotBlank String inviteCode
) {
}
