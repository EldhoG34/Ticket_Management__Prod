package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.Role;
import com.Project.Service_Management.Entity.User;

import java.util.List;

public interface RoleService {
    List<Role> findAll();
    Role findById(int id);
    Role createRole(Role temp);
    void deleteRole(int id);
    boolean existsById(int id);
}
