package com.backend.hackforge.service;

import com.backend.hackforge.dto.request.CreateTeamRequest;
import com.backend.hackforge.dto.request.JoinTeamRequest;
import com.backend.hackforge.dto.response.MemberResponse;
import com.backend.hackforge.dto.response.TeamResponse;
import com.backend.hackforge.entity.Hackathon;
import com.backend.hackforge.entity.Team;
import com.backend.hackforge.entity.User;
import com.backend.hackforge.enums.UserRole;
import com.backend.hackforge.repository.HackathonRepository;
import com.backend.hackforge.repository.TeamRepository;
import com.backend.hackforge.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TeamService {

    private final TeamRepository teamRepository;
    private  final UserRepository userRepository;
    private final HackathonRepository hackathonRepository;

    public TeamService(TeamRepository teamRepository, UserRepository userRepository, HackathonRepository hackathonRepository) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.hackathonRepository = hackathonRepository;
    }

    @Transactional
    public TeamResponse createTeam(Long hackathonId, CreateTeamRequest request,Long userId){
        User leader=getUser(userId, UserRole.PARTICIPANT);
        Hackathon hackathon=validateRegistration(hackathonId,userId);
        Team team=new Team();
        team.setName(request.name().trim());
        team.setHackathon(hackathon);
        team.setLeader(leader);
        team.setInviteCode(UUID.randomUUID().toString());
        team.getMembers().add(leader);

        return toResponse(teamRepository.save(team),userId);
    }

    @Transactional
    public TeamResponse joinTeam(JoinTeamRequest request,Long userId){
        User user=getUser(userId,UserRole.PARTICIPANT);
        Team team=teamRepository.findByInviteCode(request.inviteCode().trim());
        if (team==null||!team.getHackathon().getId().equals(request.hackathonId())){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Invalid invite code for this hackathon");
        }

        Hackathon hackathon=validateRegistration(team.getHackathon().getId(),userId);
        if (team.getMembers().size()>=hackathon.getMaxTeamSize()){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Team is full");
        }
        team.getMembers().add(user);
        return toResponse(team,userId);
    }

    public TeamResponse getMyTeam(Long hackathonId,  Long userId){
       getUser(userId,UserRole.PARTICIPANT);
       Team team=teamRepository.findByHackathonIdAndUserId(hackathonId,userId);
       if (team==null){
           throw new ResponseStatusException(HttpStatus.NOT_FOUND,"You have not joined a team");
       }
       return toResponse(team,userId);
    }

    private Hackathon validateRegistration(Long hackathonId,Long userId){
        Hackathon hackathon=hackathonRepository.findByIdForUpdate(hackathonId);
        if (hackathon==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Hackathon not found");
        }
        if (!LocalDateTime.now().isBefore(hackathon.getRegistrationDeadline())){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Registration has closed");
        }
        if (teamRepository.findByHackathonIdAndUserId(hackathonId,userId) !=null){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"You already belong to team");
        }
        return hackathon;
    }
    private TeamResponse toResponse(Team team,Long viewerId){
        List<MemberResponse>members=team.getMembers().stream()
                .map(member->new MemberResponse(member.getId(),member.getName()))
                .toList();
        Long leaderId=team.getLeader().getId();
        String inviteCode=leaderId.equals(viewerId)?team.getInviteCode():null;
        return new TeamResponse(team.getId(),team.getName(),leaderId,inviteCode,members);
    }
    private User getUser(Long userId, UserRole requiredRole){
        User user=userRepository.findById(userId);
        if (user==null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found");
        }
        if (user.getRole()!=requiredRole){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Access denied");
        }
        return user;
    }

    public List<TeamResponse> getAllTeams(Long hackathonId, Long userId) {
        getUser(userId,UserRole.ORGANIZER);
        Hackathon hackathon=hackathonRepository.findById(hackathonId);
        if (hackathon==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Hackathon not found");
        }
        if (!hackathon.getOrganizer().getId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You do not own this hackathon");
        }
        return teamRepository.findByHackathonId(hackathonId).stream()
                .map(team -> toResponse(team,userId))
                .toList();
    }
}
