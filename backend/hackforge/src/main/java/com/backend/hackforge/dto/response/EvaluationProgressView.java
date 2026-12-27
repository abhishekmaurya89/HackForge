package com.backend.hackforge.dto.response;

import java.util.List;

public record EvaluationProgressView(Long teamId, String teamName, int completedReviews,
                                     List<String> pendingJudgeNames) {}
