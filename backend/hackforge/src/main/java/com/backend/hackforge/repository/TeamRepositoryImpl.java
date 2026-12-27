package com.backend.hackforge.repository;


import com.backend.hackforge.entity.Team;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TeamRepositoryImpl implements TeamRepository{
    private final EntityManager entityManager;
    public TeamRepositoryImpl(EntityManager entityManager){
        this.entityManager=entityManager;
    }

    @Override
    public Team save(Team team) {
        entityManager.persist(team);
        return team;
    }

    @Override
    public Team findById(Long id) {
        return entityManager.find(Team.class,id);
    }

    @Override
    public Team findByInviteCode(String inviteCode) {
        TypedQuery<Team>query=entityManager.createQuery("select t from Team t "+"where t.inviteCode=:inviteCode",Team.class);
        query.setParameter("inviteCode",inviteCode);
        return query.getSingleResultOrNull();
    }

    @Override
    public List<Team> findByHackathonId(Long hackathonId) {
        TypedQuery<Team>query=entityManager.createQuery("select t from Team t "+"where t.hackathon.id=:hackathonId",Team.class);
        query.setParameter("hackathonId",hackathonId);
        return query.getResultList();
    }

    @Override
    public Team findByHackathonIdAndUserId(Long hackathonId, Long userId) {
        TypedQuery<Team>query=entityManager.createQuery("select t from Team t "+"join t.members m "+"where t.hackathon.id=:hackathonId "+"and m.id=:userId",Team.class);
        query.setParameter("hackathonId",hackathonId);
        query.setParameter("userId",userId);
        return query.getSingleResultOrNull();
    }

    @Override
    public Team update(Team team) {
        return entityManager.merge(team);
    }

    @Override
    public Team findByIdForUpdate(Long id) {
        return entityManager.find(Team.class,id, LockModeType.PESSIMISTIC_WRITE);
    }
}
