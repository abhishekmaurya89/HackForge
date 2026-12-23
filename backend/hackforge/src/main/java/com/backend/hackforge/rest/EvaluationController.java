package com.backend.hackforge.rest;

import com.backend.hackforge.dto.request.EvaluationRequest;
import com.backend.hackforge.dto.response.EvaluationView;
import com.backend.hackforge.entity.Evaluation;
import com.backend.hackforge.service.EvaluationService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/submissions/{id}/evaluation")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PutMapping
    public EvaluationView saveEvaluation(@PathVariable("id")Long submissionId, @Valid @RequestBody EvaluationRequest request, @AuthenticationPrincipal Long judgeID){
        return evaluationService.saveEvaluation(submissionId, request, judgeID);
    }

    @GetMapping
    public EvaluationView getEvaluation(@PathVariable("id") Long submissionId,@AuthenticationPrincipal Long judgeId){
        return evaluationService.getEvalution(submissionId, judgeId);
    }
}
