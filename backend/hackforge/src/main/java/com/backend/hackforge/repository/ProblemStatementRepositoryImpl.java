package com.backend.hackforge.repository;


import com.backend.hackforge.entity.ProblemStatement;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class ProblemStatementRepositoryImpl implements ProblemStatementRepository{
    private final EntityManager entityManager;

    @Autowired
    public ProblemStatementRepositoryImpl(EntityManager entityManager){
        this.entityManager=entityManager;
    }

    @Override
    public ProblemStatement save(ProblemStatement problem) {
        entityManager.persist(problem);
        return problem;
    }

    @Override
    public ProblemStatement findById(Long id) {
        return entityManager.find(ProblemStatement.class,id);
    }

    @Override
    public List<ProblemStatement> findByHackathonId(Long hackathonId) {
        TypedQuery<ProblemStatement> query=entityManager.createQuery("select p from ProblemStatement p "+"where p.hackathon.id=:hackathonId",ProblemStatement.class);
        query.setParameter("hackathonId",hackathonId);
        return query.getResultList();
    }

    @Override
    public void deleteById(Long id) {
        ProblemStatement problem=findById(id);
        if (problem!=null){
            entityManager.remove(problem);
        }
    }
}
