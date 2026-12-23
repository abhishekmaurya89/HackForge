package com.backend.hackforge.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "evaluations",
uniqueConstraints = @UniqueConstraint(
        name = "uk_evalution_judge",
        columnNames = {"submission_id","judge_id"}
))
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id",nullable = false)
    private Submission submission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "judge_id",nullable = false)
    private User judge;

    @NotNull
    @Min(0)
    @Max(10)
    @Column(name = "implementationScore", nullable = false)
    private Integer implementationScore;

    @NotNull
    @Min(0)
    @Max(10)
    @Column(name = "designScore", nullable = false)
    private Integer designScore;

    @NotNull
    @Min(0)
    @Max(10)
    @Column(name = "impactScore", nullable = false)
    private Integer impactScore;

    @Column(name = "feedback",length = 2000)
    private String feedback;

    @Column(name = "evaluatedAt", nullable = false,updatable = false)
    private LocalDateTime evaluatedAt;

    public Evaluation(){

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Submission getSubmission() {
        return submission;
    }

    public void setSubmission(Submission submission) {
        this.submission = submission;
    }

    public User getJudge() {
        return judge;
    }

    public void setJudge(User judge) {
        this.judge = judge;
    }

    public Integer getImplementationScore() {
        return implementationScore;
    }

    public void setImplementationScore(Integer implementationScore) {
        this.implementationScore = implementationScore;
    }

    public Integer getImpactScore() {
        return impactScore;
    }

    public void setImpactScore(Integer impactScore) {
        this.impactScore = impactScore;
    }

    public Integer getDesignScore() {
        return designScore;
    }

    public void setDesignScore(Integer designScore) {
        this.designScore = designScore;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }
}
