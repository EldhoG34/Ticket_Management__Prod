package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;


import java.util.List;
import java.util.Optional;

public interface UserService {
    List<User> findAll();
    List<User> findAll(String sortBy, String sortOrder);
    User findById(int id);
    User createUser(User temp);
    void deleteUser(int id);

    boolean existsById(int id);

    Optional<User> findByEmail(@NotBlank(message="Email cannot be blank") @Email(message="Email should be valid") String email);
}
