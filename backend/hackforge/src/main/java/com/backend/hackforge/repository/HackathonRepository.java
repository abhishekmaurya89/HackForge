package com.backend.hackforge.repository;



import com.backend.hackforge.entity.Hackathon;

import java.time.LocalDateTime;
import java.util.List;

public interface HackathonRepository {
     Hackathon save(Hackathon hackathon);
     Hackathon findById(Long id);
     Hackathon findByIdForUpdate(Long id);
     boolean hasLargerTeam(Long id, int maxSize);
     boolean conflictsWithSchedule(Long id, LocalDateTime start, LocalDateTime end);
     List<Hackathon> findAll();
     List<Hackathon> findByOrganizerId(Long organizerId);
     List<Hackathon> findByJudgeId(Long judgeId);
     Hackathon update(Hackathon hackathon);
     List<Hackathon> findByParticipantId(Long userId);
}
