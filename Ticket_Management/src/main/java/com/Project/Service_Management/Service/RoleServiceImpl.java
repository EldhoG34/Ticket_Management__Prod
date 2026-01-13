package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.Role;
import com.Project.Service_Management.Entity.User;
import com.Project.Service_Management.Repository.RoleRepository;
import com.Project.Service_Management.Repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class RoleServiceImpl implements RoleService{
    private RoleRepository roleRepository;


    @Override
    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    @Override
    public Role findById(int id) {
        return roleRepository.findById(id).orElse(null);
    }

    @Override
    public Role createRole(Role temp) {
        return roleRepository.save(temp);
    }

    @Override
    public void deleteRole(int id) {
        if (roleRepository.existsById(id)) {
            roleRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("Role not found with id: " + id);
        }
    }

    @Override
    public boolean existsById(int id) {
        return roleRepository.existsById(id);
    }
}
