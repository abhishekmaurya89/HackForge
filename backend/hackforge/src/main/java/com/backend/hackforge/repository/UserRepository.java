package com.backend.hackforge.repository;

import com.backend.hackforge.entity.User;
import com.backend.hackforge.enums.UserRole;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserRepository {
     User save(User user);
     User findById(Long id);
     Optional<User> findByEmail(String email);
     List<User> findByIdsAndRole(Set<Long> ids, UserRole role);

}
