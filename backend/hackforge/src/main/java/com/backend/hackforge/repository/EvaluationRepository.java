package com.backend.hackforge.repository;



import com.backend.hackforge.entity.Evaluation;

import java.util.List;
import java.util.Optional;

public interface EvaluationRepository {

     Evaluation save(Evaluation evaluation);

     Evaluation findById(Long id);

     List<Evaluation> findByHackathonId(Long hackathonId);

     Optional<Evaluation>findBySubmissionIdAndJudgeId(Long submissionId,Long judgeId);

     Evaluation update(Evaluation evaluation);
}
