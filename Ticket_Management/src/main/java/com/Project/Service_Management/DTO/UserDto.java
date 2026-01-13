package com.Project.Service_Management.DTO;

import com.Project.Service_Management.Entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private int id;
    private String name;
    private String email;
    private boolean active = true;
    private LocalDateTime createdAt;
    private Set<RoleDto> roles = new HashSet<>();
    private Set<ServiceRequestDto> services = new HashSet<>();



}
