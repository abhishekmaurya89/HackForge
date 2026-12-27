package com.backend.hackforge.service;

import com.backend.hackforge.dto.request.SubmissionRequest;
import com.backend.hackforge.dto.response.SubmissionView;
import com.backend.hackforge.entity.Hackathon;
import com.backend.hackforge.entity.Submission;
import com.backend.hackforge.entity.Team;
import com.backend.hackforge.repository.SubmissionRepository;
import com.backend.hackforge.repository.TeamRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@PreAuthorize("hasRole('PARTICIPANT')")
public class SubmissionService {

    private final TeamRepository teamRepository;
    private final SubmissionRepository submissionRepository;

    public SubmissionService(TeamRepository teamRepository, SubmissionRepository submissionRepository) {
        this.teamRepository = teamRepository;
        this.submissionRepository = submissionRepository;
    }

    @Transactional
    public SubmissionView saveSubmission(Long teamId, SubmissionRequest request,Long userId){
        Team team=teamRepository.findByIdForUpdate(teamId);
        validateTeamMember(team,userId);
        Hackathon hackathon=team.getHackathon();
        LocalDateTime now=LocalDateTime.now();
        if (now.isBefore(hackathon.getStartDate())){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Hackathon has not started yet");
        }
        if (!now.isBefore(hackathon.getEndDate())){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Submission deadline passed");
        }

        Submission submission = submissionRepository.findByTeamId(teamId);
        if (submission==null){
            submission=new Submission();
            submission.setTeam(team);
            submission.setSubmittedAt(now);
        }
        else {
            submission.setUpdatedAt(now);
        }
        submission.setDescription(request.description().trim());
        submission.setDemoUrl(request.demoUrl().trim());
        submission.setGithubUrl(request.githubUrl().trim());
        submission.setTechStack(request.techStack());
        if (submission.getId()==null){
            submissionRepository.save(submission);
        }
        return SubmissionView.from(submission);
    }

    @Transactional
    public SubmissionView getSubmission(Long teamId,Long userId){
        Team team=teamRepository.findById(teamId);
        validateTeamMember(team,userId);
        Submission submission = submissionRepository.findByTeamId(teamId);
        if (submission==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No submission found");
        }
        return SubmissionView.from(submission);
    }

    private void validateTeamMember(Team team, Long userId) {
        if (team == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Team not found");
        }
        boolean isMember=team.getMembers().stream().anyMatch(member->member.getId().equals(userId));
        if (!isMember){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You are not a member of this team");
        }
    }
}
