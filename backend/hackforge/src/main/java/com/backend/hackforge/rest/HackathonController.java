package com.backend.hackforge.rest;

import com.backend.hackforge.dto.request.CreateHackathonRequest;
import com.backend.hackforge.dto.request.JudgeSelection;
import com.backend.hackforge.dto.response.*;
import com.backend.hackforge.service.HackathonService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class HackathonController {
    private final HackathonService hackathonService;

    public HackathonController(HackathonService hackathonService) {
        this.hackathonService = hackathonService;
    }

    @GetMapping("/users/judges")
    public List<JudgeOption> judges(@RequestParam("email") @Email String email) {
        return hackathonService.judges(email);
    }

    @GetMapping("/hackathons/{id}/judges")
    public JudgeAssignmentView assignedJudges(@PathVariable("id") Long id,
                                              @AuthenticationPrincipal Long userId) {
        return hackathonService.assignedJudges(id, userId);
    }

    @PostMapping("/hackathons")
    @ResponseStatus(HttpStatus.CREATED)
    public EventView create(@Valid @RequestBody CreateHackathonRequest request, @AuthenticationPrincipal Long userId){
        return hackathonService.create(request,userId);
    }

    @PutMapping("/hackathons/{id}")
    public EventView updateJudges(@PathVariable("id") Long id, @Valid @RequestBody JudgeSelection selection,@AuthenticationPrincipal Long userId){
        return hackathonService.replaceJudges(id,selection.judgeIds(),userId);
    }

    @PutMapping("/hackathons/{id}/details")
    public HackathonResponse updateDetails(@PathVariable Long id, @Valid @RequestBody CreateHackathonRequest request,
                                            @AuthenticationPrincipal Long userId) {
        return hackathonService.updateDetails(id, request, userId);
    }

    @GetMapping("/hackathons/mine")
    public List<EventView>mine(@AuthenticationPrincipal Long userId){
        return hackathonService.mine(userId);
    }

    @GetMapping("/hackathons/{id}/submissions")
    public List<SubmissionView>submissions(@PathVariable("id") Long id, @AuthenticationPrincipal Long userId){
        return hackathonService.submissions(id,userId);
    }

    @GetMapping("/hackathons/{id}/evaluation-progress")
    public List<EvaluationProgressView> evaluationProgress(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return hackathonService.evaluationProgress(id, userId);
    }

    @GetMapping("/hackathons/{id}/leaderboard/preview")
    public LeaderboardView preview(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return hackathonService.preview(id, userId);
    }

    @GetMapping("/hackathons/{id}/leaderboard")
    public LeaderboardView leaderboard(@PathVariable Long id) {
        return hackathonService.publishedLeaderboard(id);
    }

    @PostMapping("/hackathons/{id}/publish-results")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void publishResults(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        hackathonService.publishResults(id, userId);
    }

    @GetMapping("/hackathons")
    public List<HackathonResponse> getAllHackathons(){
        return hackathonService.getAllHackathons();
    }

    @GetMapping("/hackathons/{id}")
    public HackathonResponse getHackathonById(@PathVariable("id") Long id){
        return hackathonService.getHackathonById(id);
    }

    @GetMapping("/participants/me/hackathons")
    public List<HackathonResponse>getJoinedHackathons(@AuthenticationPrincipal Long userId){
        return hackathonService.getJoinedHackathons(userId);
    }
}
