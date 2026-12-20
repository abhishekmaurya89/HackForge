package com.backend.hackforge.repository;

import com.backend.hackforge.entity.User;
import com.hackforge.backend.enums.UserRole;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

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
    public User findByEmail(String email) {
        TypedQuery<User>query=entityManager.createQuery("SELECT u FROM User u WHERE u.email=:email",User.class);
        query.setParameter("email",email);
        return query.getSingleResult();
    }

    @Override
    public List<User> findByRole(UserRole role) {
        TypedQuery<User> query=entityManager.createQuery("select u from User u where u.role=:role",User.class);
        query.setParameter("role",role);
        return query.getResultList();
    }
}
