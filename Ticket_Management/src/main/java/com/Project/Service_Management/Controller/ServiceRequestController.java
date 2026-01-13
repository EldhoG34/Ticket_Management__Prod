package com.Project.Service_Management.Controller;

import com.Project.Service_Management.DTO.ServiceRequestCreateDto;
import com.Project.Service_Management.DTO.ServiceRequestDto;
import com.Project.Service_Management.DTO.ServiceRequestUpdateDto;
import com.Project.Service_Management.Entity.*;
import com.Project.Service_Management.Exception.ResourceNotFoundException;
import com.Project.Service_Management.Exception.UnauthorizedAccessException;
import com.Project.Service_Management.Service.CategoryService;
import com.Project.Service_Management.Service.ServiceRequestService;
import com.Project.Service_Management.Service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("api/service-requests")
public class ServiceRequestController {

    private ServiceRequestService serviceRequestService;
    private CategoryService categoryService;
    private UserService userService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ServiceRequestDto> getAllServiceRequests() {
        List<ServiceRequest> requests = serviceRequestService.findAll();
        return requests.stream()
                .map(this::convertToDto)
                .toList();
    }

    @GetMapping("{id}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequest getServiceRequestById(@PathVariable int id) {
        ServiceRequest temp = serviceRequestService.findById(id);
        if(temp==null)
            throw new ResourceNotFoundException("Srevice Request with given id not found!!!");
        return temp;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRequestDto createServiceRequest(@Valid @RequestBody ServiceRequestCreateDto body) {
        User createdUser = userService.findById(body.getCreatedById());
        if (createdUser == null) {
            throw new ResourceNotFoundException("User not found with id: " + body.getCreatedById());
        }
        Category createdCategory = categoryService.findById(body.getCategoryId());
        if (createdCategory == null) {
            throw new ResourceNotFoundException("Category not found with id: " + body.getCategoryId());
        }
        Priority priority = body.getPriority() != null ? body.getPriority() : Priority.MEDIUM;
        ServiceRequest request = new ServiceRequest(body.getTitle(), body.getDescription(), Status.OPEN, priority, createdUser, createdCategory);
        return convertToDto(serviceRequestService.createServiceRequest(request));
    }

    @PatchMapping("{id}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto updateServiceRequest(
            @PathVariable int id, 
            @Valid @RequestBody ServiceRequestUpdateDto updateDto) {
        
        // 1. Check if service request exists
        ServiceRequest request = serviceRequestService.findById(id);
        if (request == null) {
            throw new ResourceNotFoundException("Service request not found with id: " + id);
        }

        // 2. Verify the user is the creator of this service request

        // 3. Verify the user exists

        // 4. Update only title and description (only fields users can modify)
        boolean hasUpdates = false;
        if (updateDto.getTitle() != null && !updateDto.getTitle().trim().isEmpty()) {
            request.setTitle(updateDto.getTitle());
            hasUpdates = true;
        }
        if (updateDto.getDescription() != null && !updateDto.getDescription().trim().isEmpty()) {
            request.setDesc(updateDto.getDescription());
            hasUpdates = true;
        }

        // 5. If no valid updates provided, return current state
        if (!hasUpdates) {
            return convertToDto(request);
        }

        // 6. Update timestamp (createdBy and createdAt remain unchanged)
        request.setUpdatedAt(LocalDateTime.now());
        // Note: createdBy and createdAt are NOT modified - they remain as original values

        // 7. Save and return
        ServiceRequest updatedRequest = serviceRequestService.updateServiceRequest(request);
        return convertToDto(updatedRequest);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteServiceRequest(@PathVariable int id) {
        if (!serviceRequestService.existsById(id)) {
            throw new ResourceNotFoundException("Service request not found with id: " + id);
        }
        serviceRequestService.deleteServiceRequest(id);
    }

    @PatchMapping("/status/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void updateStatus(@PathVariable int id,@RequestBody Status status){
        ServiceRequest request = serviceRequestService.findById(id);
        if (request == null) {
            throw new ResourceNotFoundException("Service request not found with id: " + id);
        }
        request.setStatus(status);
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

        // Set createdBy information
        if (request.getCreatedBy() != null) {
            dto.setCreatedById(request.getCreatedBy().getId());
            dto.setCreatedByName(request.getCreatedBy().getName());
        }

        // Set category information
        if (request.getCategory() != null) {
            dto.setCategoryId(request.getCategory().getId());
            dto.setCategoryName(request.getCategory().getName());
        }

        return dto;
    }
}
