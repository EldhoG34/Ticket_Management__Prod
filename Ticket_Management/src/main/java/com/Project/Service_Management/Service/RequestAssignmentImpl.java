package com.Project.Service_Management.Service;

import com.Project.Service_Management.DTO.RequestAssignmentDto;
import com.Project.Service_Management.Entity.RequestAssignment;
import com.Project.Service_Management.Entity.User;
import com.Project.Service_Management.Repository.RequestAssignmentRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class RequestAssignmentImpl implements RequestAssignmentService{
    private RequestAssignmentRepository requestAssignmentRepository;


    @Override
    public List<RequestAssignment> findAll() {
        return requestAssignmentRepository.findAll();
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
    public List<RequestAssignmentDto> findAssignedTo(User currentUser) {
        return requestAssignmentRepository.findByAssignedTo(currentUser).stream().map(RequestAssignmentDto::convertToDto).toList();
    }
}
