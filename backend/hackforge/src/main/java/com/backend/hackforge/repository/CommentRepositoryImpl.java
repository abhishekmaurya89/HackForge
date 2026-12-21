package com.backend.hackforge.repository;

import com.backend.hackforge.entity.Comment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class CommentRepositoryImpl implements CommentRepository{
    private final EntityManager entityManager;
    public CommentRepositoryImpl(EntityManager entityManager){
        this.entityManager=entityManager;
    }
    @Override
    public Comment save(Comment comment) {
        entityManager.persist(comment);
        return comment;
    }

    @Override
    public Comment findById(Long id) {
        return entityManager.find(Comment.class,id);
    }

    @Override
    public List<Comment> findByTeamId(Long teamId) {
        TypedQuery<Comment>query=entityManager.createQuery("select c from Comment c "+"join fetch c.author "+"where c.team.id=:teamId "+"order by c.createdAt asc, c.id asc",Comment.class);
        query.setParameter("teamId",teamId);
        return query.getResultList();
    }

    @Override
    public List<Comment> findByTaskId(Long taskId) {
        TypedQuery<Comment>query=entityManager.createQuery("select c from Comment c "+"join fetch c.author "+"where c.task.id=:taskId "+"order by c.createdAt asc, c.id asc",Comment.class);
        query.setParameter("taskId",taskId);
        return query.getResultList();
    }

    @Override
    public void deleteById(Long id) {
        Comment comment=findById(id);
        entityManager.remove(comment);
    }

}
