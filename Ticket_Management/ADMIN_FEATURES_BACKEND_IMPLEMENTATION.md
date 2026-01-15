# Admin Features Backend Implementation Guide

This guide provides complete backend implementation code for all new admin features.

## Table of Contents
1. [List All Users](#1-list-all-users)
2. [List All Audit Logs](#2-list-all-audit-logs)
3. [List All Request Assignments](#3-list-all-request-assignments)
4. [Create New Category](#4-create-new-category)
5. [Create New Role](#5-create-new-role)

---

## 1. List All Users

### 1.1 Update AdminController.java

**Add to imports:**
```java
import com.Project.Service_Management.DTO.UserDto;
import java.util.stream.Collectors;
```

**Add method:**
```java
@GetMapping("/users")
public String listAllUsers(Model model) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return "redirect:/login";
    }

    // Get all users and convert to DTOs with roles
    List<User> allUsers = userService.findAll();
    List<UserDto> userDtos = allUsers.stream()
            .map(user -> {
                UserDto dto = UserDto.convertToUserDto(user);
                // Manually set roles to avoid lazy loading issues
                if (user.getRoles() != null) {
                    Set<RoleDto> roleDtos = user.getRoles().stream()
                            .map(role -> {
                                RoleDto roleDto = new RoleDto();
                                roleDto.setId(role.getId());
                                roleDto.setName(role.getName());
                                return roleDto;
                            })
                            .collect(Collectors.toSet());
                    dto.setRoles(roleDtos);
                }
                return dto;
            })
            .collect(Collectors.toList());

    model.addAttribute("users", userDtos);
    model.addAttribute("currentUser", currentUser);
    return "admin/users";
}
```

**Note:** You may need to update `UserDto` to include roles. If `UserDto.convertToUserDto()` doesn't include roles, you can modify it or use the approach above.

---

## 2. List All Audit Logs

### 2.1 Create RequestAuditLogDto Converter (if not exists)

**Add to RequestAuditLogDto.java:**
```java
public static RequestAuditLogDto convertToDto(RequestAuditLog log) {
    RequestAuditLogDto dto = new RequestAuditLogDto();
    dto.setId(log.getId());
    dto.setAction(log.getAction());
    dto.setOldStatus(log.getOldStatus());
    dto.setNewStatus(log.getNewStatus());
    dto.setChangedAt(log.getChangedAt());
    
    if (log.getServiceRequest() != null) {
        dto.setServiceRequestTitle(log.getServiceRequest().getTitle());
    }
    
    if (log.getChangedBy() != null) {
        dto.setChangedByUserName(log.getChangedBy().getName());
    }
    
    return dto;
}
```

### 2.2 Update AdminController.java

**Add to imports:**
```java
import com.Project.Service_Management.DTO.RequestAuditLogDto;
import com.Project.Service_Management.Entity.RequestAuditLog;
import com.Project.Service_Management.Service.RequestAuditLogService;
```

**Add to constructor dependencies:**
```java
private RequestAuditLogService requestAuditLogService;
```

**Add method:**
```java
@GetMapping("/audit-logs")
public String listAuditLogs(Model model) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return "redirect:/login";
    }

    // Get all audit logs and convert to DTOs
    List<RequestAuditLog> auditLogs = requestAuditLogService.findAll();
    List<RequestAuditLogDto> auditLogDtos = auditLogs.stream()
            .map(RequestAuditLogDto::convertToDto)
            .collect(Collectors.toList());

    model.addAttribute("auditLogs", auditLogDtos);
    model.addAttribute("currentUser", currentUser);
    return "admin/audit-logs";
}
```

---

## 3. List All Request Assignments

### 3.1 Create RequestAssignmentDto Converter (if not exists)

**Add to RequestAssignmentDto.java:**
```java
public static RequestAssignmentDto convertToDto(RequestAssignment assignment) {
    RequestAssignmentDto dto = new RequestAssignmentDto();
    dto.setId(assignment.getId());
    dto.setAssignedAt(assignment.getAssignedAt());
    
    if (assignment.getServiceRequest() != null) {
        ServiceRequest sr = assignment.getServiceRequest();
        dto.setTitle(sr.getTitle());
        dto.setStatus(sr.getStatus());
        dto.setPriority(sr.getPriority());
        dto.setCreatedAt(sr.getCreatedAt());
        
        if (sr.getCreatedBy() != null) {
            dto.setCreatedByName(sr.getCreatedBy().getName());
        }
    }
    
    if (assignment.getAssignedTo() != null) {
        dto.setAssignedTo(assignment.getAssignedTo().getName());
    }
    
    if (assignment.getAssignedBy() != null) {
        dto.setAssignedBy(assignment.getAssignedBy().getName());
    }
    
    return dto;
}
```

### 3.2 Update AdminController.java

**Add to imports:**
```java
import com.Project.Service_Management.DTO.RequestAssignmentDto;
```

**Add method:**
```java
@GetMapping("/assignments")
public String listAssignments(Model model) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return "redirect:/login";
    }

    // Get all request assignments and convert to DTOs
    List<RequestAssignment> assignments = requestAssignmentService.findAll();
    List<RequestAssignmentDto> assignmentDtos = assignments.stream()
            .map(RequestAssignmentDto::convertToDto)
            .collect(Collectors.toList());

    model.addAttribute("assignments", assignmentDtos);
    model.addAttribute("currentUser", currentUser);
    return "admin/assignments";
}
```

---

## 4. Create New Category

### 4.1 Create CategoryCreateDto.java

**Create new file: `src/main/java/com/Project/Service_Management/DTO/CategoryCreateDto.java`**
```java
package com.Project.Service_Management.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryCreateDto {
    
    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 100, message = "Category name must be between 2 and 100 characters")
    private String name;
}
```

### 4.2 Update AdminController.java

**Add to imports:**
```java
import com.Project.Service_Management.DTO.CategoryCreateDto;
import com.Project.Service_Management.Entity.Category;
import com.Project.Service_Management.Service.CategoryService;
```

**Add to constructor dependencies:**
```java
private CategoryService categoryService;
```

**Add methods:**
```java
@GetMapping("/categories/create")
public String showCreateCategoryForm(Model model) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return "redirect:/login";
    }

    model.addAttribute("category", new CategoryCreateDto());
    model.addAttribute("currentUser", currentUser);
    return "admin/create-category";
}

@PostMapping("/categories/create")
public String createCategory(@Valid @ModelAttribute("category") CategoryCreateDto categoryDto,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return "redirect:/login";
    }

    if (result.hasErrors()) {
        model.addAttribute("currentUser", currentUser);
        return "admin/create-category";
    }

    try {
        // Check if category name already exists
        List<Category> existingCategories = categoryService.findAll();
        boolean nameExists = existingCategories.stream()
                .anyMatch(cat -> cat.getName().equalsIgnoreCase(categoryDto.getName()));
        
        if (nameExists) {
            redirectAttributes.addFlashAttribute("error", "Category with this name already exists.");
            return "redirect:/admin/categories/create";
        }

        // Create category entity
        Category newCategory = new Category(categoryDto.getName());
        Category savedCategory = categoryService.createCategory(newCategory);
        
        redirectAttributes.addFlashAttribute("success", "Category created successfully!");
        return "redirect:/admin/dashboard";
        
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", "Failed to create category: " + e.getMessage());
        return "redirect:/admin/categories/create";
    }
}
```

---

## 5. Create New Role

### 5.1 Create RoleCreateDto.java

**Create new file: `src/main/java/com/Project/Service_Management/DTO/RoleCreateDto.java`**
```java
package com.Project.Service_Management.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleCreateDto {
    
    @NotBlank(message = "Role name is required")
    @Size(min = 2, max = 50, message = "Role name must be between 2 and 50 characters")
    @Pattern(regexp = "^[A-Z_]+$", message = "Role name must be in uppercase letters and underscores only")
    private String name;
}
```

### 5.2 Update AdminController.java

**Add to imports:**
```java
import com.Project.Service_Management.DTO.RoleCreateDto;
```

**Add methods:**
```java
@GetMapping("/roles/create")
public String showCreateRoleForm(Model model) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return "redirect:/login";
    }

    model.addAttribute("role", new RoleCreateDto());
    model.addAttribute("currentUser", currentUser);
    return "admin/create-role";
}

@PostMapping("/roles/create")
public String createRole(@Valid @ModelAttribute("role") RoleCreateDto roleDto,
                        BindingResult result,
                        Model model,
                        RedirectAttributes redirectAttributes) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return "redirect:/login";
    }

    if (result.hasErrors()) {
        model.addAttribute("currentUser", currentUser);
        return "admin/create-role";
    }

    try {
        // Check if role name already exists
        List<Role> existingRoles = roleService.findAll();
        boolean nameExists = existingRoles.stream()
                .anyMatch(role -> role.getName().equalsIgnoreCase(roleDto.getName()));
        
        if (nameExists) {
            redirectAttributes.addFlashAttribute("error", "Role with this name already exists.");
            return "redirect:/admin/roles/create";
        }

        // Create role entity
        Role newRole = new Role(roleDto.getName().toUpperCase());
        Role savedRole = roleService.createRole(newRole);
        
        redirectAttributes.addFlashAttribute("success", "Role created successfully!");
        return "redirect:/admin/dashboard";
        
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", "Failed to create role: " + e.getMessage());
        return "redirect:/admin/roles/create";
    }
}
```

---

## 6. Update Security Configuration

### 6.1 Update DemoSecurityConfig.java

**Add these routes to the `authorizeHttpRequests` section:**
```java
.requestMatchers("/admin/users").hasRole("ADMIN")
.requestMatchers("/admin/audit-logs").hasRole("ADMIN")
.requestMatchers("/admin/assignments").hasRole("ADMIN")
.requestMatchers("/admin/categories/create").hasRole("ADMIN")
.requestMatchers("/admin/roles/create").hasRole("ADMIN")
```

---

## 7. Summary of Required Changes

### Files to Modify:
1. **AdminController.java** - Add all new endpoints
2. **RequestAuditLogDto.java** - Add `convertToDto()` static method
3. **RequestAssignmentDto.java** - Add `convertToDto()` static method
4. **UserDto.java** - Ensure roles can be set (may need to update `convertToUserDto()`)
5. **DemoSecurityConfig.java** - Add security rules for new routes

### Files to Create:
1. **CategoryCreateDto.java** - DTO for category creation
2. **RoleCreateDto.java** - DTO for role creation

### Dependencies to Add to AdminController:
- `RequestAuditLogService`
- `CategoryService`
- Already have: `UserService`, `RequestAssignmentService`, `RoleService`

---

## 8. Testing Checklist

- [ ] List all users displays correctly with roles
- [ ] List all audit logs displays correctly
- [ ] List all request assignments displays correctly
- [ ] Create category form validates and saves
- [ ] Create role form validates and saves
- [ ] All routes are properly secured (admin only)
- [ ] Success/error messages display correctly
- [ ] Navigation links work correctly

---

## 9. Notes

1. **Lazy Loading**: When fetching users with roles, ensure roles are loaded within a transaction to avoid `LazyInitializationException`.

2. **DTO Conversion**: The DTO converters help avoid lazy loading issues and provide clean data to the view.

3. **Validation**: Both Category and Role creation include name uniqueness checks to prevent duplicates.

4. **Role Naming**: Role names are automatically converted to uppercase to maintain consistency.

5. **Error Handling**: All endpoints include proper error handling with user-friendly messages.
