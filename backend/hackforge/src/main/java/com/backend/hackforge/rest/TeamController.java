package com.backend.hackforge.rest;

import com.backend.hackforge.dto.request.CreateTeamRequest;
import com.backend.hackforge.dto.request.JoinTeamRequest;
import com.backend.hackforge.dto.response.TeamResponse;
import com.backend.hackforge.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TeamController {
    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping("hackathons/{id}/teams")
    @ResponseStatus(HttpStatus.CREATED)
    public TeamResponse create(@PathVariable("id") Long hackathonId, @Valid @RequestBody CreateTeamRequest request, @AuthenticationPrincipal Long userId){
        return teamService.createTeam(hackathonId,request,userId);
    }

    @PostMapping("/teams/join")
    public TeamResponse join(@Valid @RequestBody JoinTeamRequest request, @AuthenticationPrincipal Long userId){
        return teamService.joinTeam(request,userId);
    }

    @GetMapping("/hackathons/{id}/teams/mine")
    public TeamResponse mine(@PathVariable("id") Long hackathonId,@AuthenticationPrincipal Long id){
        return teamService.getMyTeam(hackathonId,id);
    }

    @GetMapping("/hackathons/{id}/teams")
    public List<TeamResponse> list(@PathVariable("id") Long hackathonId,@AuthenticationPrincipal Long userId){
        return teamService.getAllTeams(hackathonId,userId);
    }
}
