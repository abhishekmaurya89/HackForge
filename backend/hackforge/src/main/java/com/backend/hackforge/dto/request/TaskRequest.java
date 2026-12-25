package com.backend.hackforge.dto.request;

import com.backend.hackforge.enums.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record TaskRequest(
        @NotBlank(message = "Task title is required")
        @Size(max = 255)
        String title,

        @Size(max = 255)
        String description,

        @NotNull(message = "Priority is required")
        TaskPriority priority,

        @NotNull(message = "Due date is required")
        LocalDateTime dueDate,

        @NotNull(message = "Assignee is required")
        @Positive
        Long assignedToId
) {
}
