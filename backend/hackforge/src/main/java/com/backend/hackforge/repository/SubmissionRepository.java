package com.backend.hackforge.repository;


import com.backend.hackforge.entity.Submission;

import java.util.List;

public interface SubmissionRepository {
     Submission save(Submission submission);
     Submission findById(Long id);
     List<Submission> findByTeamId(Long teamId);
     List<Submission> findByHackathonId(Long hackathonId);
     Submission update(Submission submission);
}
