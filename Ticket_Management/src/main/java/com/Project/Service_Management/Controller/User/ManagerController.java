package com.Project.Service_Management.Controller.User;

import com.Project.Service_Management.DTO.RequestAssignmentDto;
import com.Project.Service_Management.Entity.*;
import com.Project.Service_Management.Exception.ResourceNotFoundException;
import com.Project.Service_Management.Service.RequestAssignmentService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/manager")
@AllArgsConstructor
public class ManagerController {
    private RequestAssignmentService requestAssignmentService;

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
    public String ticketsAssignedToMe(Model model) {
        List<RequestAssignmentDto> assignmentDtos = requestAssignmentService.findAssignedTo(getCurrentUser());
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
        return "employee/ticket-details";
    }


//    @PatchMapping("/status/{id}")
//    @ResponseStatus(HttpStatus.OK)
//    public void updateStatus(@PathVariable int id, @RequestBody Status status) {
//        RequestAssignment request = requestAssignmentService.findById(id);
//        if (request == null) {
//            throw new ResourceNotFoundException("Service request not found with id: " + id);
//        }
//        request.setStatus(status);
//    }

    @GetMapping("updateTicketStatus/{id}")
    public String ShowupdateTicketStatusScreen(@PathVariable int id, Model model) {
        RequestAssignment ticket = requestAssignmentService.findById(id);
        model.addAttribute("ticket", RequestAssignmentDto.convertToDto(ticket));
        model.addAttribute("statuses", Status.values());
        return "manager/update-ticket-status";
    }
}
