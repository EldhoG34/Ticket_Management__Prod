package com.Project.Service_Management.Service;

import com.Project.Service_Management.DTO.ServiceRequestDto;
import com.Project.Service_Management.Entity.ServiceRequest;
import com.Project.Service_Management.Entity.User;
import com.Project.Service_Management.Repository.ServiceRequestRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@AllArgsConstructor
@Service
public class ServiceRequestImpl implements ServiceRequestService{
    private ServiceRequestRepository serviceRequestRepository;


    @Override
    public List<ServiceRequestDto> findAll() {
        return    serviceRequestRepository.findAll()
                .stream()
                .map(ServiceRequestDto::convertToDto)
                .toList();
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
}
