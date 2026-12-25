package com.backend.hackforge.repository;

import com.backend.hackforge.entity.Comment;
import com.backend.hackforge.entity.Task;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TaskRepositoryImpl implements TaskRepository {

    private final EntityManager entityManager;

    public TaskRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Task save(Task task) {
        entityManager.persist(task);
        return task;
    }

    @Override
    public List<Comment> findByTaskId(Long taskId) {
        return entityManager.createQuery("select c from Comment c "+ "where c.task.id = :taskId "+"ORDER by c.createdAt ASC", Comment.class)
                .setParameter("taskId", taskId)
                .getResultList();
    }

    @Override
    public Task findById(Long id) {
        return entityManager.find(Task.class, id);
    }

    @Override
    public List<Task> findByTeamId(Long teamId) {
        TypedQuery<Task> query= entityManager.createQuery("select t from Task t "+ "join fetch t.createdBy "+"join fetch t.assignedTo "+"where t.team.id = :teamId "+ "order by t.dueDate asc",Task.class);
        query.setParameter("teamId", teamId);
        return query.getResultList();
    }

    @Override
    public Task update(Task task) {
        return entityManager.merge(task);
    }

    @Override
    public void deleteById(Long id) {
        Task task = findById(id);
        if (task != null) {
            entityManager.remove(task);
        }
    }
}
