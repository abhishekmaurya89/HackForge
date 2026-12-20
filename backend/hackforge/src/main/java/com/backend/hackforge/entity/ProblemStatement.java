package com.hackforge.backend.entity;

import com.hackforge.backend.enums.Difficulty;
import jakarta.persistence.*;

@Entity
@Table(name = "problem_statements")
public class ProblemStatement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "description",nullable = false,length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty",nullable = false)
    private Difficulty difficulty;

    @Column(name = "expectedOutcome",nullable = false)
    private String expectedOutcome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hackathon_id",nullable = false)
    private Hackathon hackathon;

    public ProblemStatement(){

    }
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getExpectedOutcome() {
        return expectedOutcome;
    }

    public void setExpectedOutcome(String expectedOutcome) {
        this.expectedOutcome = expectedOutcome;
    }

    public Hackathon getHackathon() {
        return hackathon;
    }

    public void setHackathon(Hackathon hackathon) {
        this.hackathon = hackathon;
    }

}
