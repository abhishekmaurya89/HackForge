package com.hackforge.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "hackathons")
public class Hackathon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "title",nullable = false)
    private String title;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "theme", nullable = false)
    private String theme;

    @Column(name = "registrationDeadline",nullable = false)
    private LocalDateTime registrationDeadline;

    @Column(name = "startDate",nullable = false)
    private LocalDateTime startDate;

    @Column(name = "endDate",nullable = false)
    private LocalDateTime endDate;

    @Column(name = "milestoneOneDeadline",nullable = false)
    private LocalDateTime milestoneOneDeadline;

    @Column(name = "milestoneTwoDeadline",nullable = false)
    private LocalDateTime milestoneTwoDeadline;

    @Column(name = "maxTeamSize",nullable = false)
    private Integer maxTeamSize;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizer_id", nullable = false)
    private User organizer;

    @ManyToMany
    @JoinTable(
            name = "hackathon_judges",
            joinColumns = @JoinColumn(name = "hackathon_id"),
            inverseJoinColumns = @JoinColumn(name = "judge_id")
    )
    private Set<User> assignedJudges;

    @Column(name = "resultPublished",nullable = false)
    private boolean resultPublished=false;

    public Hackathon(){

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public LocalDateTime getMilestoneOneDeadline() {
        return milestoneOneDeadline;
    }

    public void setMilestoneOneDeadline(LocalDateTime milestoneOneDeadline) {
        this.milestoneOneDeadline = milestoneOneDeadline;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(LocalDateTime registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }

    public LocalDateTime getMilestoneTwoDeadline() {
        return milestoneTwoDeadline;
    }

    public void setMilestoneTwoDeadline(LocalDateTime milestoneTwoDeadline) {
        this.milestoneTwoDeadline = milestoneTwoDeadline;
    }

    public Integer getMaxTeamSize() {
        return maxTeamSize;
    }

    public User getOrganizer() {
        return organizer;
    }

    public void setOrganizer(User organizer) {
        this.organizer = organizer;
    }

    public void setMaxTeamSize(Integer maxTeamSize) {
        this.maxTeamSize = maxTeamSize;
    }

    public Set<User> getAssignedJudges() {
        return assignedJudges;
    }

    public void setAssignedJudges(Set<User> assignedJudges) {
        this.assignedJudges = assignedJudges;
    }

    public boolean isResultPublished() {
        return resultPublished;
    }

    public void setResultPublished(boolean resultPublished) {
        this.resultPublished = resultPublished;
    }
}
