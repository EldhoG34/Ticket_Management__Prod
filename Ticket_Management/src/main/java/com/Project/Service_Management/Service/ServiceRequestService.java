package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.ServiceRequest;
import com.Project.Service_Management.Entity.User;

import java.util.List;

public interface ServiceRequestService {
    List<ServiceRequest> findAll();
    ServiceRequest findById(int id);
    ServiceRequest createServiceRequest(ServiceRequest temp);
    void deleteServiceRequest(int id);

    boolean existsById(int id);

    ServiceRequest updateServiceRequest(ServiceRequest request);
}
