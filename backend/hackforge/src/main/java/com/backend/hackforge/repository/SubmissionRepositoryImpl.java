package com.backend.hackforge.repository;

import com.backend.hackforge.entity.Submission;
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
    public Submission findByTeamId(Long teamId) {
        TypedQuery<Submission>query=entityManager.createQuery("select s from Submission s where s.team.id = :teamId",Submission.class);
        query.setParameter("teamId",teamId);
        return query.getSingleResultOrNull();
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
