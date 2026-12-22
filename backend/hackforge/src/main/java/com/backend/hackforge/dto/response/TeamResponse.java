package com.backend.hackforge.dto.response;

import java.util.List;

public record TeamResponse(
        Long id,
        String name,
        Long leaderId,
        String inviteCode,
        List<MemberResponse> members
) {
}
