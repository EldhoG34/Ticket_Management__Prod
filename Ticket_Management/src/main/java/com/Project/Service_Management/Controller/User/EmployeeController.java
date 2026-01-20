package com.Project.Service_Management.Controller.User;

import com.Project.Service_Management.DTO.ServiceRequestCreateDto;
import com.Project.Service_Management.DTO.ServiceRequestDto;
import com.Project.Service_Management.Entity.*;
import com.Project.Service_Management.Service.CategoryService;
import com.Project.Service_Management.Service.ServiceRequestService;
import com.Project.Service_Management.Service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/employee")
@AllArgsConstructor
public class EmployeeController {

    private final UserService userService;
    private final ServiceRequestService serviceRequestService;
    private final CategoryService categoryService;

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

        // Fetch user fresh from database to avoid lazy loading issues
        User user = userService.findById(currentUser.getId());
        if (user == null) {
            return "redirect:/login";
        }

        // Get ticket count using repository method (avoids lazy loading)
        long ticketsCount = serviceRequestService.countByCreatedBy(user);

        model.addAttribute("user", user);
        model.addAttribute("ticketsCount", ticketsCount);
        return "employee/dashboard";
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
        return "employee/profile";
    }

    @GetMapping("/tickets")
    public String viewTickets(@RequestParam (defaultValue = "createdAt", required = false) String sortBy,@RequestParam (defaultValue = "desc", required = false) String sortOrder, Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Fetch user fresh from database to avoid lazy loading issues
        User user = userService.findById(currentUser.getId());
        if (user == null) {
            return "redirect:/login";
        }
        List<ServiceRequest> requests;
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            requests = serviceRequestService.findByCreatedBy(user, sortBy, sortOrder);
        } else {
            requests = serviceRequestService.findByCreatedBy(user);
        }
        // Get tickets using repository method (avoids lazy loading)
        List<ServiceRequestDto> tickets = requests.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        model.addAttribute("tickets", tickets);
        model.addAttribute("user", user);
        return "employee/tickets";
    }

    @GetMapping("/tickets/create")
    public String showCreateTicketForm(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        List<Category> categories = categoryService.findAll();
        model.addAttribute("ticket", new ServiceRequestCreateDto());
        model.addAttribute("categories", categories);
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("user", currentUser);
        return "employee/create-ticket";
    }

    @PostMapping("/tickets/create")
    public String createTicket(@Valid @ModelAttribute("ticket") ServiceRequestCreateDto ticketDto,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            List<Category> categories = categoryService.findAll();
            model.addAttribute("categories", categories);
            model.addAttribute("priorities", Priority.values());
            model.addAttribute("user", currentUser);
            return "employee/create-ticket";
        }

        try {
            // Fetch user fresh from database to ensure it's a managed entity
            User user = userService.findById(currentUser.getId());
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "User not found");
                return "redirect:/employee/tickets/create";
            }

            // Validate category
            if (ticketDto.getCategoryId() == null) {
                redirectAttributes.addFlashAttribute("error", "Category is required");
                return "redirect:/employee/tickets/create";
            }

            // Create the service request
            Category category = categoryService.findById(ticketDto.getCategoryId());
            if (category == null) {
                redirectAttributes.addFlashAttribute("error", "Category not found");
                return "redirect:/employee/tickets/create";
            }

            // Handle priority - convert string to enum if needed, default to MEDIUM
            Priority priority = Priority.MEDIUM;
            if (ticketDto.getPriority() != null) {
                priority = ticketDto.getPriority();
            }

            // Create ServiceRequest entity
            ServiceRequest request = new ServiceRequest(
                    ticketDto.getTitle(),
                    ticketDto.getDescription(),
                    Status.OPEN,
                    priority,
                    user,
                    category
            );

            // Save the request
            ServiceRequest savedRequest = serviceRequestService.createServiceRequest(request);
            
            // Verify it was saved
            if (savedRequest != null && savedRequest.getId() > 0) {
                redirectAttributes.addFlashAttribute("success", "Ticket created successfully!");
                return "redirect:/employee/tickets";
            } else {
                redirectAttributes.addFlashAttribute("error", "Failed to save ticket. Please try again.");
                return "redirect:/employee/tickets/create";
            }
        } catch (Exception e) {
            // Log the full exception for debugging
            System.err.println("Error creating ticket: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to create ticket: " + 
                (e.getMessage() != null ? e.getMessage() : "Unknown error occurred"));
            return "redirect:/employee/tickets/create";
        }
    }

    @GetMapping("/tickets/{id}")
    public String viewTicketDetails(@PathVariable int id, Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        ServiceRequest ticket = serviceRequestService.findById(id);
        if (ticket == null || ticket.getCreatedBy().getId() != currentUser.getId()) {
            return "redirect:/employee/tickets";
        }

        model.addAttribute("ticket", convertToDto(ticket));
        model.addAttribute("user", currentUser);
        return "employee/ticket-details";
    }

    private ServiceRequestDto convertToDto(ServiceRequest request) {
        ServiceRequestDto dto = new ServiceRequestDto();
        dto.setId(request.getId());
        dto.setTitle(request.getTitle());
        dto.setDescription(request.getDesc());
        dto.setStatus(request.getStatus());
        dto.setPriority(request.getPriority());
        dto.setCreatedAt(request.getCreatedAt());
        dto.setUpdatedAt(request.getUpdatedAt());

        if (request.getCreatedBy() != null) {
            dto.setCreatedById(request.getCreatedBy().getId());
            dto.setCreatedByName(request.getCreatedBy().getName());
        }

        if (request.getCategory() != null) {
            dto.setCategoryId(request.getCategory().getId());
            dto.setCategoryName(request.getCategory().getName());
        }

        return dto;
    }
}
