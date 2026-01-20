package com.Project.Service_Management.Service;

import com.Project.Service_Management.DTO.ServiceRequestDto;
import com.Project.Service_Management.Entity.ServiceRequest;
import com.Project.Service_Management.Entity.User;

import java.util.List;

public interface ServiceRequestService {
    List<ServiceRequestDto> findAll();
    List<ServiceRequestDto> findAll(String sortBy, String sortOrder);  
    ServiceRequest findById(int id);
    ServiceRequest createServiceRequest(ServiceRequest temp);
    void deleteServiceRequest(int id);

    boolean existsById(int id);

    ServiceRequest updateServiceRequest(ServiceRequest request);
    
    List<ServiceRequest> findByCreatedBy(User user);
    long countByCreatedBy(User user);

    List<ServiceRequest> findByCreatedBy(User user, String sortBy, String sortOrder);
}
