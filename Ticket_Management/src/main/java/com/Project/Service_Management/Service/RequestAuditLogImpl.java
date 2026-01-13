package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.RequestAssignment;
import com.Project.Service_Management.Entity.RequestAuditLog;
import com.Project.Service_Management.Repository.RequestAssignmentRepository;
import com.Project.Service_Management.Repository.RequestAuditLogRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class RequestAuditLogImpl implements RequestAuditLogService{
    private RequestAuditLogRepository requestAuditLogRepository;

    @Override
    public List<RequestAuditLog> findAll() {
        return requestAuditLogRepository.findAll();
    }

    @Override
    public RequestAuditLog findById(int id) {
        return requestAuditLogRepository.findById(id).orElse(null);
    }

    @Override
    public RequestAuditLog createRequestAuditLog(RequestAuditLog temp) {
        return  requestAuditLogRepository.save(temp);
    }

    @Override
    public void deleteRequestAuditLog(int id) {
        if (requestAuditLogRepository.existsById(id)) {
            requestAuditLogRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("Request audit log not found with id: " + id);
        }
    }

    @Override
    public boolean existsById(int id) {
        return requestAuditLogRepository.existsById(id);
    }
}
