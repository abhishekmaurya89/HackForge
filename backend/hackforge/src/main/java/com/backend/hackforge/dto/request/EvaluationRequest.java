package com.backend.hackforge.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EvaluationRequest(
        @NotNull @Min(0) @Max(10) Integer implementationScore,
        @NotNull @Min(0) @Max(10) Integer designScore,
        @NotNull @Min(0) @Max(10) Integer impactScore,
        @Size(max = 2000)
        String feedback
        ) {
}
