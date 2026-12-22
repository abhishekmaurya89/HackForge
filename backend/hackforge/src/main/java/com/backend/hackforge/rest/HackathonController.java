package com.backend.hackforge.rest;

import com.backend.hackforge.dto.request.CreateHackathonRequest;
import com.backend.hackforge.dto.request.JudgeSelection;
import com.backend.hackforge.dto.response.EventView;
import com.backend.hackforge.dto.response.JudgeOption;
import com.backend.hackforge.dto.response.SubmissionView;
import com.backend.hackforge.service.HackathonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class HackathonController {
    private final HackathonService hackathonService;

    public HackathonController(HackathonService hackathonService) {
        this.hackathonService = hackathonService;
    }

    @GetMapping("/users/judges")
    public List<JudgeOption>judges(@RequestParam(name = "email",required = false)String email){
        return hackathonService.judges(email);
    }

    @PostMapping("/hackathons")
    @ResponseStatus(HttpStatus.CREATED)
    public EventView create(@Valid @RequestBody CreateHackathonRequest request, Principal current){
        return hackathonService.create(request,current.getName());
    }

    @PutMapping("/hackathons/{id}")
    public EventView updateJudges(@PathVariable("id") Long id, @Valid @RequestBody JudgeSelection selection,Principal current){
        return hackathonService.replaceJudges(id,selection.judgeIds(),current.getName());
    }

    @GetMapping("/hackathons/mine")
    public List<EventView>mine(Principal current){
        return hackathonService.mine(current.getName());
    }

    @GetMapping("/hackathons/{id}/submissions")
    public List<SubmissionView>submissions(@PathVariable("id") Long id, Principal current){
        return hackathonService.submissions(id,current.getName());
    }
}
