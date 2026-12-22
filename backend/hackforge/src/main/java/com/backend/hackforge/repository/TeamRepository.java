package com.backend.hackforge.repository;


import com.backend.hackforge.entity.Team;

import java.util.List;

public interface TeamRepository {

     Team save(Team team);
     Team findById(Long id);
     Team findByInviteCode(String inviteCode);
     List<Team> findByHackathonId(Long hackathonId);
     Team findByHackathonIdAndUserId(Long hackathonId,Long userId);
     Team update(Team team);
     Team findByIdForUpdate(Long id);
}
