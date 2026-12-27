package com.backend.hackforge.repository;


import com.backend.hackforge.entity.Hackathon;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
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
    public boolean hasLargerTeam(Long id, int maxSize) {

        TypedQuery<Long> query = entityManager.createQuery(
                "select t.id from Team t " +
                        "where t.hackathon.id = :id " +
                        "and size(t.members) > :maxSize", Long.class);

        query.setParameter("id", id);
        query.setParameter("maxSize", maxSize);
        query.setMaxResults(1);
        return !query.getResultList().isEmpty();
    }
    @Override
    public boolean conflictsWithSchedule(Long id, LocalDateTime start, LocalDateTime end) {
        TypedQuery<Long> query = entityManager.createQuery(
                "select h.id from Hackathon h " +
                        "where h.id = :id and (" +
                        "exists (select t.id from Task t " +
                        "where t.team.hackathon = h " +
                        "and (t.dueDate < :startDate or t.dueDate > :endDate)) " +
                        "or exists (select s.id from Submission s " +
                        "where s.team.hackathon = h " +
                        "and (s.submittedAt < :startDate " +
                        "or s.submittedAt >= :endDate " +
                        "or s.updatedAt >= :endDate)) " +
                        "or exists (select e.id from Evaluation e " +
                        "where e.submission.team.hackathon = h " +
                        "and e.evaluatedAt < :endDate))", Long.class);
        query.setParameter("id", id);
        query.setParameter("startDate", start);
        query.setParameter("endDate", end);
        return !query.getResultList().isEmpty();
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

    @Override
    public List<Hackathon> findByParticipantId(Long userId) {
        TypedQuery<Hackathon> query = entityManager.createQuery("select  distinct h from Team t "+ "join t.hackathon h " +"join t.members m " + "where m.id=:userId "+"order by h.startDate" , Hackathon.class);
        query.setParameter("userId", userId);
        return query.getResultList();
    }

}
