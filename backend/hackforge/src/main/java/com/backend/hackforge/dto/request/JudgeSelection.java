package com.backend.hackforge.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record JudgeSelection(
        Set<@NotNull @Positive Long>judgeIds
) {
}
