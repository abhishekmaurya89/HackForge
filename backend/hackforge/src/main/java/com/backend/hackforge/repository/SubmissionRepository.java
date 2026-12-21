package com.backend.hackforge.repository;


import com.backend.hackforge.entity.Submission;
import com.hackforge.backend.enums.MilestoneType;

import java.util.List;

public interface SubmissionRepository {
     Submission save(Submission submission);
     Submission findById(Long id);
     List<Submission> findByTeamId(Long teamId);
     Submission findByTeamIdAndMilestoneType(Long teamId, MilestoneType milestoneType);
     List<Submission> findByHackathonId(Long hackathonId);
     Submission update(Submission submission);
}
