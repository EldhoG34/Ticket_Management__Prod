package com.Project.Service_Management.Controller.User;

import com.Project.Service_Management.DTO.*;
import com.Project.Service_Management.Entity.*;
import com.Project.Service_Management.Service.*;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@AllArgsConstructor
public class AdminController {

    private ServiceRequestService serviceRequestService;
    private RequestAssignmentService requestAssignmentService;
    private RequestAuditLogService requestAuditLogService;
    private  CategoryService categoryService;
    private UserService userService;
    private RoleService roleService;


    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            return userDetails.getUser();
        }
        return null;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", currentUser);
        return "admin/dashboard";
    }

    @GetMapping("/tickets")
    public String tickets(
            @RequestParam(defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(defaultValue = "desc", required = false) String sortOrder,
            Model model){
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // Get all service requests with sorting
        List<ServiceRequestDto> services = serviceRequestService.findAll(sortBy, sortOrder);
        
        // Get all users for reassignment dropdown
        List<User> allUsers = userService.findAll();
        List<UserDto> userDtos = allUsers.stream()
                .map(UserDto::convertToUserDto)
                .collect(Collectors.toList());
        
        model.addAttribute("user", currentUser);
        model.addAttribute("services", services);
        model.addAttribute("users", userDtos);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortOrder", sortOrder);
        return "admin/tickets";
    }

    @PostMapping("/reassign")
    public String reassignTicket(@RequestParam("serviceRequestId") Integer serviceRequestId,
                                 @RequestParam("assignedToId") Integer assignedToId,
                                 RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            redirectAttributes.addFlashAttribute("error", "User not authenticated");
            return "redirect:/admin/tickets";
        }

        try {
            // Get entities
            ServiceRequest serviceRequest = serviceRequestService.findById(serviceRequestId);
            User assignedTo = userService.findById(assignedToId);
            User assignedBy = userService.findById(currentUser.getId());

            if (serviceRequest == null) {
                redirectAttributes.addFlashAttribute("error", "Service request not found");
                return "redirect:/admin/tickets";
            }

            if (assignedTo == null) {
                redirectAttributes.addFlashAttribute("error", "User to assign not found");
                return "redirect:/admin/tickets";
            }

            // Create RequestAssignment
            RequestAssignment assignment = new RequestAssignment(
                    LocalDateTime.now(),
                    serviceRequest,
                    assignedTo,
                    assignedBy
            );

            requestAssignmentService.createRequestAssignment(assignment);
            
            redirectAttributes.addFlashAttribute("success", "Ticket reassigned successfully!");
            return "redirect:/admin/tickets";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error reassigning ticket: " + e.getMessage());
            return "redirect:/admin/tickets";
        }
    }
    @GetMapping("/profile")
    public String profile(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Fetch user fresh from database to avoid lazy loading issues
        User user = userService.findById(currentUser.getId());
        if (user == null) {
            return "redirect:/login";
        }

        // Get ticket count using repository method (avoids lazy loading)
        long ticketsCount = serviceRequestService.countByCreatedBy(user);
        model.addAttribute("ticketsCount", ticketsCount);
        model.addAttribute("user", user);
        return "admin/profile";
    }

    @GetMapping("users/create")
    public String showCreateUserForm(Model model){
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        List<Role> roles= roleService.findAll();
        model.addAttribute("user", new UserCreateDto());
        model.addAttribute("roles", roles);
        model.addAttribute("currentUser", currentUser);
        return "admin/create-user";
    }

    @PostMapping("users/create")
    public String createUser(@Valid @ModelAttribute("user") UserCreateDto userDto,Model model, RedirectAttributes redirectAttributes,
                             BindingResult result,@RequestParam(value = "roleIds" , required = false) List<Integer> roleIds){
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        if(result.hasErrors()){
            List<Role> roles = roleService.findAll();
            model.addAttribute("roles", roles);
            model.addAttribute("currentUser", currentUser);
            return "admin/create-user";
        }
        try{
            Optional<User> existingUser= userService.findByEmail(userDto.getEmail());
            if(existingUser.isPresent()){
                redirectAttributes.addFlashAttribute("error", "Email already exists. Please use a different email.");
                return "redirect:/admin/users/create";
            }
            User newUser=new User(userDto.getName(),userDto.getEmail(),userDto.getPassword());
            if(roleIds!=null && !roleIds.isEmpty()){
                Set<Role> roles= roleIds.stream().map(roleService::findById).filter(Objects::nonNull).collect(Collectors.toSet());
                newUser.setRoles(roles);
            }
        User savedUser= userService.createUser(newUser);
        redirectAttributes.addFlashAttribute("Success","User Created Successfully");
        return "redirect:/admin/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create user: " + e.getMessage());
            return "redirect:/admin/users/create";
        }
    }

    @GetMapping("/users")
    public String listAllUser(
            @RequestParam(defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(defaultValue = "desc", required = false) String sortOrder,
            Model model){
        User currentUser= getCurrentUser();
        if(currentUser==null)
            return "redirect:/login";

        // Get all users with sorting
        List<User> allUsers = userService.findAll(sortBy, sortOrder);
        List<UserDto> userDtos = allUsers.stream().map(user -> {
            UserDto dto = UserDto.convertToUserDto(user);
            if(user.getRoles()!=null) {
                Set<RoleDto> roleDtos = user.getRoles().stream().map(role -> {
                            RoleDto roleDto = new RoleDto();
                            roleDto.setName(role.getName());
                            return roleDto;
                        })
                        .collect(Collectors.toSet());
                dto.setRoles(roleDtos);
            }
            return dto;
        }).collect(Collectors.toList());
        
        model.addAttribute("users", userDtos);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortOrder", sortOrder);
        return "admin/users";
    }

    @GetMapping("/audit-logs")
    public String listAuditLogs(
            @RequestParam(defaultValue = "changedAt", required = false) String sortBy,
            @RequestParam(defaultValue = "desc", required = false) String sortOrder, 
            Model model){
        User currentUser = getCurrentUser();
        if(currentUser == null)
            return "redirect:/login";
        
        List<RequestAuditLog> auditLogs = requestAuditLogService.findAll(sortBy, sortOrder);
        List<RequestAuditLogDto> auditLogDtos = auditLogs.stream()
                .map(RequestAuditLogDto::convertToDto)
                .collect(Collectors.toList());
        
        model.addAttribute("auditLogs", auditLogDtos);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortOrder", sortOrder);
        return "admin/audit-logs";
    }

    @GetMapping("/assignments")
    public String listAssignments(
            @RequestParam(defaultValue = "assignedAt", required = false) String sortBy,
            @RequestParam(defaultValue = "desc", required = false) String sortOrder, 
            Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null)
            return "redirect:/login";
        
        List<RequestAssignment> assignments = requestAssignmentService.findAll(sortBy,sortOrder);
        List<RequestAssignmentDto> assignmentDtos = assignments.stream()
                .map(RequestAssignmentDto::convertToDto)
                .collect(Collectors.toList());
        
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("assignments", assignmentDtos);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortOrder", sortOrder);
        return "admin/assignments";
    }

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

    @PostMapping("categories/create")
    public String createCategory(Model model,@Valid @ModelAttribute("category")CategoryCreateDto categoryDto,
                                 BindingResult result,RedirectAttributes redirectAttributes
                                 )
    {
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

    @GetMapping("roles/create")
    public String showCreateRoleForm(Model model)
    {
        User currentUser=getCurrentUser();
        if(currentUser==null)
            return "redirect:/login";
        model.addAttribute("role",new RoleDto());
        model.addAttribute("currentUser",currentUser);
        return "admin/create-role";
    }

    @PostMapping("roles/create")
    public String createRole(@Valid @ModelAttribute("role") RoleDto roleDto,BindingResult result,Model model,RedirectAttributes redirectAttributes){
        User currentUser=getCurrentUser();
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
            Role newRole = new Role(roleDto.getName().toUpperCase());
            Role savedRole = roleService.createRole(newRole);

            redirectAttributes.addFlashAttribute("success", "Role created successfully!");
            return "redirect:/admin/dashboard";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create role: " + e.getMessage());
            return "redirect:/admin/roles/create";
        }
    }
}
