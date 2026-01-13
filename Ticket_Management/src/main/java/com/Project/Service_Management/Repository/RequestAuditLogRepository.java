package com.Project.Service_Management.Repository;

import com.Project.Service_Management.Entity.RequestAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RequestAuditLogRepository extends JpaRepository<RequestAuditLog,Integer> {
}
