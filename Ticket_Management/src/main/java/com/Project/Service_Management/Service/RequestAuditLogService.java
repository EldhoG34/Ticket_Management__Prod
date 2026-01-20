package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.RequestAuditLog;

import java.util.List;

public interface RequestAuditLogService {
    List<RequestAuditLog> findAll(String sortBy, String sortOrder);
    List<RequestAuditLog> findAll( );
    RequestAuditLog findById(int id);
    RequestAuditLog createRequestAuditLog(RequestAuditLog temp);
    void deleteRequestAuditLog(int id);
    boolean existsById(int id);
}
