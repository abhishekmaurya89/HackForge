package com.backend.hackforge.repository;

import com.backend.hackforge.entity.Submission;
import com.hackforge.backend.enums.MilestoneType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SubmissionRepositoryImpl implements SubmissionRepository {

    private final EntityManager entityManager;

    @Autowired
    public SubmissionRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Submission save(Submission submission) {
        entityManager.persist(submission);
        return submission;
    }

    @Override
    public Submission findById(Long id) {
        return entityManager.find(Submission.class,id);
    }

    @Override
    public List<Submission> findByTeamId(Long teamId) {
        TypedQuery<Submission>query=entityManager.createQuery("select s from Submission s "+"where s.team.id=:teamId "+"order by s.submittedAt asc",Submission.class);
        query.setParameter("teamId",teamId);
        return query.getResultList();
    }

    @Override
    public Submission findByTeamIdAndMilestoneType(Long teamId, MilestoneType milestoneType) {
        TypedQuery<Submission>query=entityManager.createQuery("select s from Submission s "+"where s.team.id=:teamId "+"and s.milestoneType=:milestoneType "+"order by s.submittedAt asc",Submission.class);
        query.setParameter("teamId",teamId);
        query.setParameter("milestoneType",milestoneType);
        return query.getSingleResult();
    }

    @Override
    public List<Submission> findByHackathonId(Long hackathonId) {
        TypedQuery<Submission>query=entityManager.createQuery("select s from Submission s "+"join fetch s.team "+"where s.team.hackathon.id=:hackathonId",Submission.class);
        query.setParameter("hackathonId",hackathonId);
        return query.getResultList();
    }

    @Override
    public Submission update(Submission submission) {
        return entityManager.merge(submission);
    }
}
