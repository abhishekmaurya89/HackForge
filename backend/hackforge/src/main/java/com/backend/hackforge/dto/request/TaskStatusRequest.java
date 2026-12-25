package com.backend.hackforge.dto.request;

import com.backend.hackforge.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(

        @NotNull
        TaskStatus status
) {
}
