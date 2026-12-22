package com.backend.hackforge.rest;

import com.backend.hackforge.dto.request.SubmissionRequest;
import com.backend.hackforge.dto.response.SubmissionView;
import com.backend.hackforge.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teams/{teamId}/submission")
public class SubmissionController {
    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PutMapping
    public SubmissionView saveSubmission(@PathVariable("teamId") Long teamId, @Valid @RequestBody SubmissionRequest request,@AuthenticationPrincipal Long userId){
        return submissionService.saveSubmission(teamId,request,userId);
    }

    @GetMapping
    public SubmissionView getSubmission(@PathVariable("teamId") Long teamId,@AuthenticationPrincipal Long userId){
        return submissionService.getSubmission(teamId,userId);
    }
}
