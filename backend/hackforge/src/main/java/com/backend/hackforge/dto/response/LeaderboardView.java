package com.backend.hackforge.dto.response;

import java.util.List;

public record LeaderboardView(
        Long hackathonId,
        String hackathonTitle,
        boolean resultPublished,
        int totalJudges,
        List <TeamRanking> rankings
) {
}
