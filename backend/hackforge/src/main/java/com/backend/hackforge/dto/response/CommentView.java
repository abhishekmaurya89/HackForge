package com.backend.hackforge.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record CommentView(
        Long id,
        String content,
        Long authorId,
        String authorName,
        LocalDateTime createdAt,
        List<MentionedUser>mentioedUsers
) {
}

