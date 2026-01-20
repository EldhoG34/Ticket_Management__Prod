package com.Project.Service_Management.Controller.User;

import com.Project.Service_Management.DTO.RequestAssignmentDto;
import com.Project.Service_Management.Entity.*;
import com.Project.Service_Management.Exception.ResourceNotFoundException;
import com.Project.Service_Management.Service.RequestAssignmentService;
import com.Project.Service_Management.Service.RequestAuditLogService;
import com.Project.Service_Management.Service.ServiceRequestService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/manager")
@AllArgsConstructor
public class ManagerController {
    private RequestAssignmentService requestAssignmentService;
    private RequestAuditLogService requestAuditLogService;
    private ServiceRequestService serviceRequestService;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            return userDetails.getUser();
        }
        return null;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @RequestParam(defaultValue = "MANAGER") String type,
            Model model) {

        model.addAttribute("dashboard", type);
        return "manager/dashboard"; // ONLY dashboard.html
    }

    @GetMapping("/tickets/assignedToMe")
    public String ticketsAssignedToMe(@RequestParam(defaultValue = "assignedAt" ,required = false)String sortBy,@RequestParam(defaultValue = "asc",required = false)String sortOrder, Model model) {
        List<RequestAssignmentDto> assignmentDtos = requestAssignmentService.findAssignedTo(getCurrentUser(),sortBy,sortOrder);
        model.addAttribute("assignments", assignmentDtos);
        return "manager/assignmentsList"; // ONLY dashboard.html
    }

    @GetMapping("ticket/{id}")
    public String getRequestAssignmentById(@PathVariable int id, Model model) {
        RequestAssignment temp = requestAssignmentService.findById(id);
        if (temp == null) {
            throw new IllegalArgumentException("Request assignment not found with id: " + id);
        }
        model.addAttribute("ticket", RequestAssignmentDto.convertToDto(temp));
        return "manager/ticket-details";
    }


    @PostMapping("/updateTicketStatus/{id}")
    public String updateStatus(@PathVariable int id, @RequestParam String status, @RequestParam String action) {
        // Get the RequestAssignment first (id is the assignment id)
        RequestAssignment assignment = requestAssignmentService.findById(id);
        if (assignment == null) {
            throw new ResourceNotFoundException("Request assignment not found with id: " + id);
        }
        
        // Get the ServiceRequest from the assignment
        ServiceRequest request = assignment.getServiceRequest();
        if (request == null) {
            throw new ResourceNotFoundException("Service request not found for assignment id: " + id);
        }
        
        // Get current user for audit log
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            throw new ResourceNotFoundException("Current user not found");
        }
        
        // Parse the enum values from strings
        Status newStatus;
        AuditActions auditAction;
        try {
            newStatus = Status.valueOf(status.toUpperCase());
            auditAction = AuditActions.valueOf(action.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status or action value: " + e.getMessage());
        }
        
        // Get old status before updating
        Status oldStatus = request.getStatus();
        
        // Update the status
        request.setStatus(newStatus);
        
        // Save the updated ServiceRequest
        ServiceRequest savedRequest = serviceRequestService.updateServiceRequest(request);
        
        // Create and save the audit log
        RequestAuditLog auditLog = new RequestAuditLog(
            auditAction, 
            oldStatus, 
            newStatus, 
            LocalDateTime.now(), 
            savedRequest, 
            currentUser
        );
        RequestAuditLog savedLog = requestAuditLogService.createRequestAuditLog(auditLog);
        
        // Redirect back to the ticket details page
        return "redirect:/manager/ticket/" + id;
    }

    @GetMapping("updateTicketStatus/{id}")
    public String ShowupdateTicketStatusScreen(@PathVariable int id, Model model) {
        RequestAssignment ticket = requestAssignmentService.findById(id);
        model.addAttribute("ticket", RequestAssignmentDto.convertToDto(ticket));
        model.addAttribute("statuses", Status.values());
        model.addAttribute("actions", AuditActions.values());
        return "manager/update-ticket-status";
    }
}
