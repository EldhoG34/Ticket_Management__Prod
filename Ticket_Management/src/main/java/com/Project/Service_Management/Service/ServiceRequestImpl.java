package com.Project.Service_Management.Service;

import com.Project.Service_Management.DTO.ServiceRequestDto;
import com.Project.Service_Management.Entity.ServiceRequest;
import com.Project.Service_Management.Entity.User;
import com.Project.Service_Management.Repository.ServiceRequestRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@AllArgsConstructor
@Service
public class ServiceRequestImpl implements ServiceRequestService{
    private ServiceRequestRepository serviceRequestRepository;


    @Override
    public List<ServiceRequestDto> findAll() {
        return serviceRequestRepository.findAll()
                .stream()
                .map(ServiceRequestDto::convertToDto)
                .toList();
    }

    @Override
    public List<ServiceRequestDto> findAll(String sortBy, String sortOrder) {
        sortBy = sortBy != null ? sortBy.trim().replaceAll("^['\"]|['\"]$", "") : "createdAt";
        
        String actualSort = mapSortFieldToEntityPath(sortBy);
        Sort.Direction direction = "desc".equalsIgnoreCase(sortOrder) 
            ? Sort.Direction.DESC 
            : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, actualSort);
        
        return serviceRequestRepository.findAll(sort)
                .stream()
                .map(ServiceRequestDto::convertToDto)
                .toList();
    }

    /**
     * Maps user-friendly sort field names to actual entity field paths
     */
    private String mapSortFieldToEntityPath(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return "createdAt";
        }
        
        return switch (sortBy.toLowerCase()) {
            case "id" -> "id";
            case "title" -> "title";
            case "status" -> "status";
            case "priority" -> "priority";
            case "createdat", "created_at", "created" -> "createdAt";
            case "createdby", "created_by" -> "createdBy.name"; // Nested property
            case "updatedat", "updated_at", "updated" -> "updatedAt";
            case "category" -> "category.name"; // Nested property
            default -> "createdAt"; // Default fallback
        };
    }

    @Override
    public ServiceRequest  findById(int id) {
        return serviceRequestRepository.findById(id).orElse(null);

    }

    @Override
    @Transactional
    public ServiceRequest createServiceRequest(ServiceRequest temp) {
        return  serviceRequestRepository.save(temp);
    }

    @Override
    public void deleteServiceRequest(int id) {
        if (serviceRequestRepository.existsById(id)) {
            serviceRequestRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("Service request not found with id: " + id);
        }
    }

    @Override
    public boolean existsById(int id) {
        return serviceRequestRepository.existsById(id);
    }

    @Override
    public ServiceRequest updateServiceRequest(ServiceRequest request) {
        return serviceRequestRepository.save(request);
    }

    @Override
    public List<ServiceRequest> findByCreatedBy(User user) {
        return serviceRequestRepository.findByCreatedBy(user);
    }

    @Override
    public long countByCreatedBy(User user) {
        return serviceRequestRepository.countByCreatedBy(user);
    }

    @Override
    public List<ServiceRequest> findByCreatedBy(User user, String sortBy, String sortOrder) {
        List<String> allowedSortFields = List.of("createdAt", "priority", "status", "title");

        if (!allowedSortFields.contains(sortBy)||sortBy==null|| sortBy.isBlank())
           sortBy="createdAt";
        Sort sort="desc".equalsIgnoreCase(sortOrder)?Sort.by(sortBy).ascending()
        :Sort.by(sortBy).descending();
        return serviceRequestRepository.findByCreatedBy(user,sort);
    }
}
