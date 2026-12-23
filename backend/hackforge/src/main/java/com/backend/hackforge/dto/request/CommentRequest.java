package com.backend.hackforge.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CommentRequest(
        @NotBlank @Size(max = 2000) String content,
        Set<Long> mentionedUserIds
) {
}
