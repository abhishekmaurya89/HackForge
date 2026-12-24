package com.backend.hackforge.dto.response;

import java.util.List;

public record JudgeAssignmentView(Long id, String title, List<JudgeOption> assignedJudges,
                                  boolean resultPublished) {}
