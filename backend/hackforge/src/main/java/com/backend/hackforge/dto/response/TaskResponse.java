package com.backend.hackforge.dto.response;

import com.backend.hackforge.enums.TaskPriority;
import com.backend.hackforge.enums.TaskStatus;

import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        Long teamId,
        String title,
        String description,
        TaskPriority priority,
        TaskStatus status,
        LocalDateTime dueDate,
        Long assignedToId,
        Long createdById
) {
}
