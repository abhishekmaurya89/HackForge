package com.backend.hackforge.service;

import com.backend.hackforge.dto.request.EvaluationRequest;
import com.backend.hackforge.dto.response.EvaluationView;
import com.backend.hackforge.entity.Evaluation;
import com.backend.hackforge.entity.Hackathon;
import com.backend.hackforge.entity.Submission;
import com.backend.hackforge.entity.User;
import com.backend.hackforge.repository.EvaluationRepository;
import com.backend.hackforge.repository.HackathonRepository;
import com.backend.hackforge.repository.SubmissionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@Transactional
@PreAuthorize("hasRole('JUDGE')")
public class EvaluationService {
    private final EvaluationRepository evaluationRepository;
    private final SubmissionRepository submissionRepository;
    private final HackathonRepository hackathonRepository;

    public EvaluationService(EvaluationRepository evaluationRepository, SubmissionRepository submissionRepository, HackathonRepository hackathonRepository) {
        this.evaluationRepository = evaluationRepository;
        this.submissionRepository = submissionRepository;
        this.hackathonRepository = hackathonRepository;
    }
    @Transactional
    public EvaluationView saveEvaluation(Long submissionId, EvaluationRequest request,Long judgeId){
        Submission submission=getSubmission(submissionId);
        Long hackathonId=submission.getTeam().getHackathon().getId();
        Hackathon hackathon=hackathonRepository.findByIdForUpdate(hackathonId);
        if (hackathon==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Hackathon  not found");
        }
        User judge=getAssignedJudge(hackathon,judgeId);
        if (LocalDateTime.now().isBefore(hackathon.getEndDate())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Evaluation starts after hackathon ends");
        }
        if (hackathon.isResultPublished()){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Results have already been published");
        }
        Evaluation evaluation=evaluationRepository.findBySubmissionIdAndJudgeId(submissionId,judgeId).orElseGet(Evaluation::new);
        evaluation.setImplementationScore(request.implementationScore());
        evaluation.setDesignScore(request.designScore());
        evaluation.setImpactScore(request.impactScore());
        evaluation.setFeedback(request.feedback());
        if (evaluation.getId()==null){
            evaluation.setSubmission(submission);
            evaluation.setJudge(judge);
            evaluation.setEvaluatedAt(LocalDateTime.now());
            evaluationRepository.save(evaluation);
        }
        return toEvaluationView(evaluation);

    }

    public EvaluationView getEvalution(Long submissionId,Long judgeId){
        Submission submission=getSubmission(submissionId);
        Hackathon hackathon=submission.getTeam().getHackathon();
        getAssignedJudge(hackathon,judgeId);
        Evaluation evaluation=evaluationRepository.findBySubmissionIdAndJudgeId(submissionId,judgeId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"You have not evaluated thid submission yet"));
        return toEvaluationView(evaluation);
    }

    private EvaluationView toEvaluationView(Evaluation evaluation) {
        int totalScore=evaluation.getDesignScore()+evaluation.getImpactScore()+evaluation.getImplementationScore();
        return new EvaluationView(evaluation.getId(),evaluation.getSubmission().getId(),evaluation.getImplementationScore(),evaluation.getDesignScore(),evaluation.getImpactScore(),totalScore,evaluation.getFeedback(),evaluation.getEvaluatedAt());
    }

    private User getAssignedJudge(Hackathon hackathon, Long judgeId) {
        return hackathon.getAssignedJudges().stream()
                .filter(judge->judge.getId().equals(judgeId))
                .findFirst()
                .orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"You are not assigned to this hackathon"));
    }

    private Submission getSubmission(Long submissionId) {
        Submission submission=submissionRepository.findById(submissionId);
        if (submission==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Submission not found");
        }
        return submission;
    }
}
