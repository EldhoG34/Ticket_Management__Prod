package com.Project.Service_Management.DTO;

import com.Project.Service_Management.Entity.Role;
import com.Project.Service_Management.Entity.User;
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

    public static UserDto convertToUserDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setActive(user.isActive());
        dto.setCreatedAt(user.getCreatedAt());
        // Note: Roles and services are excluded to avoid lazy loading issues
        return dto;
    }
}
