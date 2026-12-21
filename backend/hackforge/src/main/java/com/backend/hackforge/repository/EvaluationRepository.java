package com.backend.hackforge.repository;



import com.backend.hackforge.entity.Evaluation;

import java.util.List;

public interface EvaluationRepository {

     Evaluation save(Evaluation evaluation);

     Evaluation findById(Long id);

     List<Evaluation> findByHackathonId(Long hackathonId);

     Evaluation update(Evaluation evaluation);
}
