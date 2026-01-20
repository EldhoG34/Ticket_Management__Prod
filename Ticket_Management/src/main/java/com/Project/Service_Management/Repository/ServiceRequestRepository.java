package com.Project.Service_Management.Repository;

import com.Project.Service_Management.Entity.ServiceRequest;
import com.Project.Service_Management.Entity.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest,Integer> {
    List<ServiceRequest> findByCreatedBy(User user);
    List<ServiceRequest> findByCreatedBy(User user, Sort sort);
    long countByCreatedBy(User user);
}
