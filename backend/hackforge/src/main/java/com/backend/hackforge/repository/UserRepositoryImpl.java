package com.backend.hackforge.repository;

import com.backend.hackforge.entity.User;
import com.backend.hackforge.enums.UserRole;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class UserRepositoryImpl implements UserRepository{

    private final EntityManager  entityManager;

    @Autowired
    public UserRepositoryImpl(EntityManager entityManager){
        this.entityManager=entityManager;
    }

    @Override
    public User save(User user) {
        entityManager.persist(user);
        return user;
    }

    @Override
    public User findById(Long id) {
        return entityManager.find(User.class,id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        TypedQuery<User>query=entityManager.createQuery("SELECT u FROM User u WHERE u.email=:email",User.class);
        query.setParameter("email",email);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public List<User> findByIdsAndRole(Set<Long> ids, UserRole role) {
        return entityManager.createQuery("select u from User u where u.id in :ids and u.role = :role", User.class)
                .setParameter("ids", ids)
                .setParameter("role", role)
                .getResultList();
    }
}
