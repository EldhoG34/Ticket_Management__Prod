package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.RequestAuditLog;
import com.Project.Service_Management.Repository.RequestAuditLogRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class RequestAuditLogImpl implements RequestAuditLogService{
    private RequestAuditLogRepository requestAuditLogRepository;

    @Override
    public List<RequestAuditLog> findAll(String sortBy, String sortOrder) {
        sortBy = sortBy != null ? sortBy.trim().replaceAll("^['\"]|['\"]$", "") : "changedAt";
        
        String actualSort = mapSortFieldToEntityPath(sortBy);
        Sort.Direction direction = "desc".equalsIgnoreCase(sortOrder) 
            ? Sort.Direction.DESC 
            : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, actualSort);
        
        return requestAuditLogRepository.findAll(sort);
    }

    /**
     * Maps user-friendly sort field names to actual entity field paths
     */
    private String mapSortFieldToEntityPath(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return "changedAt";
        }
        
        return switch (sortBy.toLowerCase()) {
            case "id" -> "id";
            case "action" -> "action";
            case "oldstatus", "old_status" -> "oldStatus";
            case "newstatus", "new_status" -> "newStatus";
            case "changedat", "changed_at", "changed" -> "changedAt";
            case "changedby", "changed_by" -> "changedBy.name"; // Nested property
            case "servicerequest", "service_request", "title" -> "serviceRequest.title"; // Nested property
            default -> "changedAt"; // Default fallback
        };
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
    public List<RequestAuditLog> findAll() {
        return requestAuditLogRepository.findAll();
    }

    @Override
    public boolean existsById(int id) {
        return requestAuditLogRepository.existsById(id);
    }
}
