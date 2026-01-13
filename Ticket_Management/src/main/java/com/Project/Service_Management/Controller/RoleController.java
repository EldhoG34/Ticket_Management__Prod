package com.Project.Service_Management.Controller;

import com.Project.Service_Management.DTO.RoleDto;
import com.Project.Service_Management.Entity.Role;
import com.Project.Service_Management.Exception.ResourceNotFoundException;
import com.Project.Service_Management.Service.RoleService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("api/roles")
public class RoleController {

    private RoleService roleService;

    @GetMapping
    public List<RoleDto> getAllRoles() {
        List<Role> tempRole = roleService.findAll();
        return tempRole.stream().map(this::convertToDto).toList();
    }


    @GetMapping("{id}")
    public RoleDto getRoleById(@PathVariable int id) {
        Role role = roleService.findById(id);
        if (role == null) {
            throw new ResourceNotFoundException("Role not found with id: " + id);
        }
        return convertToDto(role);
    }

    @PostMapping
    public RoleDto createRole(@Valid @RequestBody RoleDto body) {

        Role temp = new Role(body.getName());
        return convertToDto(roleService.createRole(temp));
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRole(@PathVariable int id) {
        if (!roleService.existsById(id)) {
            throw new ResourceNotFoundException("Role not found with id: " + id);
        }
        roleService.deleteRole(id);
    }

    RoleDto convertToDto(Role role) {
        RoleDto tempRoleDto = new RoleDto();
        tempRoleDto.setName(role.getName());
        tempRoleDto.setId(role.getId());
        return tempRoleDto;
    }

}
