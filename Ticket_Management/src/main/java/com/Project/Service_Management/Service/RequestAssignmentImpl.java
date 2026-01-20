package com.Project.Service_Management.Service;

import com.Project.Service_Management.DTO.RequestAssignmentDto;
import com.Project.Service_Management.Entity.RequestAssignment;
import com.Project.Service_Management.Entity.User;
import com.Project.Service_Management.Repository.RequestAssignmentRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class RequestAssignmentImpl implements RequestAssignmentService{
    private RequestAssignmentRepository requestAssignmentRepository;


   

    @Override
    public List<RequestAssignment> findAll(String sortBy, String sortOrder) {
        sortBy = sortBy != null ? sortBy.trim().replaceAll("^['\"]|['\"]$", "") : "assignedAt";
        String actualSort= switch (sortBy.toLowerCase()) {
            case "assignedat", "assigned_at", "assigned" -> "assignedAt";
            case "title" -> "serviceRequest.title";  // Nested property
            case "status" -> "serviceRequest.status"; // Nested property
            case "priority" -> "serviceRequest.priority"; // Nested property
            case "createdby", "created_at", "created" -> "serviceRequest.createdBy.name"; // Nested property
            case "id" -> "id";
            default -> "assignedAt"; // Default fallback
        };

        Sort sort="desc".equalsIgnoreCase(sortOrder)? Sort.by(actualSort).descending():Sort.by(actualSort).ascending();

        return requestAssignmentRepository.findAll(sort);
    }

    

    @Override
    public RequestAssignment findById(int id) {
        return requestAssignmentRepository.findById(id).orElse(null);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public RequestAssignment createRequestAssignment(RequestAssignment temp) {
        return  requestAssignmentRepository.save(temp);
    }

    @Override
    public void deleteRequestAssignment(int id) {
        if (requestAssignmentRepository.existsById(id)) {
            requestAssignmentRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("Request assignment not found with id: " + id);
        }
    }

    @Override
    public boolean existsById(int id) {
        return requestAssignmentRepository.existsById(id);
    }

    @Override
    public List<RequestAssignmentDto> findAssignedTo(User currentUser, String sortBy, String sortOrder) {
        sortBy = sortBy != null ? sortBy.trim().replaceAll("^['\"]|['\"]$", "") : "assignedAt";
        String actualSort= switch (sortBy.toLowerCase()) {
            case "assignedat", "assigned_at", "assigned" -> "assignedAt";
            case "title" -> "serviceRequest.title";  // Nested property
            case "status" -> "serviceRequest.status"; // Nested property
            case "priority" -> "serviceRequest.priority"; // Nested property
            case "createdby", "created_at", "created" -> "serviceRequest.createdBy.name"; // Nested property
            case "id" -> "id";
            default -> "assignedAt"; // Default fallback
        };

        Sort sort="desc".equalsIgnoreCase(sortOrder)? Sort.by(actualSort).descending():Sort.by(actualSort).ascending();

        return requestAssignmentRepository.findByAssignedTo(currentUser,sort).stream().map(RequestAssignmentDto::convertToDto).toList();
    }
}
