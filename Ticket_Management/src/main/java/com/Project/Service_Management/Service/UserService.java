package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.User;

import java.util.List;

public interface UserService {
    List<User> findAll();
    User findById(int id);
    User createUser(User temp);
    void deleteUser(int id);

    boolean existsById(int id);
}
