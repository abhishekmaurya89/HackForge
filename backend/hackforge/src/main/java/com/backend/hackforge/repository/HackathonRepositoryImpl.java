package com.backend.hackforge.repository;


import com.backend.hackforge.entity.Hackathon;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class HackathonRepositoryImpl implements HackathonRepository{

    private final EntityManager entityManager;

    @Autowired
    public HackathonRepositoryImpl(EntityManager entityManager){
        this.entityManager=entityManager;
    }
    @Override
    public Hackathon save(Hackathon hackathon) {
        entityManager.persist(hackathon);
        return hackathon;
    }

    @Override
    public Hackathon findById(Long id) {
        return entityManager.find(Hackathon.class,id);
    }

    @Override
    public Hackathon findByIdForUpdate(Long id) {
        return entityManager.find(Hackathon.class,id, LockModeType.PESSIMISTIC_WRITE);
    }

    @Override
    public List<Hackathon> findAll() {
        TypedQuery<Hackathon> query=entityManager.createQuery("select h from Hackathon h order by h.startDate desc",Hackathon.class);
        return query.getResultList();
    }

    @Override
    public List<Hackathon> findByOrganizerId(Long organizerId) {
        TypedQuery<Hackathon>query=entityManager.createQuery("select h from Hackathon h "+"where h.organizer.id=:organizerId",Hackathon.class);
        query.setParameter("organizerId",organizerId);
        return query.getResultList();
    }

    @Override
    public List<Hackathon> findByJudgeId(Long judgeId) {
        TypedQuery<Hackathon> query = entityManager.createQuery("select h from Hackathon h " +"join h.assignedJudges j " + "where j.id=:judgeId", Hackathon.class);
        query.setParameter("judgeId", judgeId);
        return query.getResultList();
    }
    @Override
    public Hackathon update(Hackathon hackathon) {
        return entityManager.merge(hackathon);
    }
}
