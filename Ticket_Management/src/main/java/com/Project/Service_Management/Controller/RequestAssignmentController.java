package com.Project.Service_Management.Controller;

import com.Project.Service_Management.DTO.RequestAssignmentDto;
import com.Project.Service_Management.Entity.*;
import com.Project.Service_Management.Exception.ResourceNotFoundException;
import com.Project.Service_Management.Service.CategoryService;
import com.Project.Service_Management.Service.RequestAssignmentService;
import com.Project.Service_Management.Service.ServiceRequestService;
import com.Project.Service_Management.Service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("api/request-assignments")
public class RequestAssignmentController {

    private ServiceRequestService serviceRequestService;
    private RequestAssignmentService requestAssignmentService;
    private CategoryService categoryService;
    private UserService userService;

    @GetMapping
    public List<RequestAssignmentDto> getAllRequestAssignments() {
        List<RequestAssignment> requests = requestAssignmentService.findAll();
        return requests.stream()
                .map(this::convertToDto)
                .toList();
    }

    @GetMapping("{id}")
    public RequestAssignmentDto getRequestAssignmentById(@PathVariable int id) {
        RequestAssignment temp = requestAssignmentService.findById(id);
        if (temp == null) {
            throw new IllegalArgumentException("Request assignment not found with id: " + id);
        }
        return convertToDto(temp);
    }

    @PostMapping
    public RequestAssignmentDto createRequestAssignment(@RequestBody Map<String, Object> body) {
        int assignedToId = (Integer) body.get("assignedToId");
        int assignedById = (Integer) body.get("assignedById");
        int serviceRequestId = (Integer) body.get("serviceRequestId");
        RequestAssignment request = new RequestAssignment(LocalDateTime.now(),serviceRequestService.findById(serviceRequestId),userService.findById(assignedToId),userService.findById(assignedById));
        return convertToDto(requestAssignmentService.createRequestAssignment(request));
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRequestAssignment(@PathVariable int id) {
        if (!requestAssignmentService.existsById(id)) {
            throw new ResourceNotFoundException("Request assignment not found with id: " + id);
        }
        requestAssignmentService.deleteRequestAssignment(id);
    }

    private RequestAssignmentDto convertToDto(RequestAssignment request) {
        if (request == null) {
            return null;
        }

        RequestAssignmentDto dto = new RequestAssignmentDto();
        dto.setId(request.getId());
        dto.setAssignedAt(request.getAssignedAt());
        
        if (request.getServiceRequest() != null) {
            dto.setTitle(request.getServiceRequest().getTitle());
            dto.setStatus(request.getServiceRequest().getStatus());
            dto.setPriority(request.getServiceRequest().getPriority());
            dto.setCreatedAt(request.getServiceRequest().getCreatedAt());
            if (request.getServiceRequest().getCreatedBy() != null) {
                dto.setCreatedByName(request.getServiceRequest().getCreatedBy().getName());
            }
        }
        if (request.getAssignedBy() != null) {
            dto.setAssignedBy(request.getAssignedBy().getName());
        }
        if (request.getAssignedTo() != null) {
            dto.setAssignedTo(request.getAssignedTo().getName());
        }
        return dto;
    }
}
