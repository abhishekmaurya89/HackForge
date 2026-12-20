package com.backend.hackforge.repository;

import com.backend.hackforge.entity.User;
import com.hackforge.backend.enums.UserRole;

import java.util.List;

public interface UserRepository {
     User save(User user);
     User findById(Long id);
     User  findByEmail(String email);
     List<User> findByRole(UserRole role);

}
