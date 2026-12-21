package com.backend.hackforge.repository;


import com.backend.hackforge.entity.ProblemStatement;

import java.util.List;

public interface ProblemStatementRepository {
     ProblemStatement save(ProblemStatement problem);
     ProblemStatement findById(Long id);
     List<ProblemStatement> findByHackathonId(Long hackathonId);
     void deleteById(Long id);
}
