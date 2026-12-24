package com.backend.hackforge.repository;

import com.backend.hackforge.dto.response.TeamScore;
import com.backend.hackforge.entity.Evaluation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EvaluationRepositoryImpl implements EvaluationRepository{

    private final EntityManager entityManager;

    @Autowired
    public EvaluationRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Evaluation save(Evaluation evaluation) {
        entityManager.persist(evaluation);
        return evaluation;
    }

    @Override
    public Evaluation findById(Long id) {
        return entityManager.find(Evaluation.class,id);
    }

    @Override
    public List<Evaluation> findByHackathonId(Long hackathonId) {
        TypedQuery<Evaluation>query=entityManager.createQuery("select e from Evaluation e "+"where e.submission.team.hackathon.id=:hackathonId",Evaluation.class);
        query.setParameter("hackathonId",hackathonId);
        return query.getResultList();
    }

    @Override
    public Optional<Evaluation> findBySubmissionIdAndJudgeId(Long submissionId, Long judgeId) {
        TypedQuery<Evaluation>query=entityManager.createQuery(
                "select e from Evaluation e "
                +"where e.submission.id=:submissionId "
                +"and e.judge.id=:judgeId", Evaluation.class
        );
        query.setParameter("submissionId",submissionId);
        query.setParameter("judgeId",judgeId);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public Evaluation update(Evaluation evaluation) {
       return entityManager.merge(evaluation);
    }

    @Override
    public List<TeamScore> findTeamScores(Long hackathonId) {
        return List.of();
    }


}
