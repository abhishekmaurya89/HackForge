package com.backend.hackforge.repository;

import com.backend.hackforge.entity.User;
import com.hackforge.backend.enums.UserRole;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
     User save(User user);
     User findById(Long id);
     Optional<User> findByEmail(String email);
     List<User> findByRole(UserRole role);

}
