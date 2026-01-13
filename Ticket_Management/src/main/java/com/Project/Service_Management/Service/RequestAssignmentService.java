package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.RequestAssignment;
import com.Project.Service_Management.Entity.ServiceRequest;

import java.util.List;

public interface RequestAssignmentService {
    List<RequestAssignment> findAll();
    RequestAssignment findById(int id);
    RequestAssignment createRequestAssignment(RequestAssignment temp);
    void deleteRequestAssignment(int id);
    boolean existsById(int id);
}
