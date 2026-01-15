package com.Project.Service_Management.DTO;

import com.Project.Service_Management.Entity.AuditActions;
import com.Project.Service_Management.Entity.RequestAuditLog;
import com.Project.Service_Management.Entity.ServiceRequest;
import com.Project.Service_Management.Entity.Status;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RequestAuditLogDto {
    private int id;
    private AuditActions action;
    private Status oldStatus;
    private Status newStatus;
    private LocalDateTime changedAt;
    private String serviceRequestTitle;
    private String changedByUserName;

    public static RequestAuditLogDto convertToDto(RequestAuditLog log) {
        RequestAuditLogDto dto = new RequestAuditLogDto();
        dto.setId(log.getId());
        dto.setAction(log.getAction());
        dto.setOldStatus(log.getOldStatus());
        dto.setNewStatus(log.getNewStatus());
        dto.setChangedAt(log.getChangedAt());

        if (log.getServiceRequest() != null) {
            dto.setServiceRequestTitle(log.getServiceRequest().getTitle());
        }

        if (log.getChangedBy() != null) {
            dto.setChangedByUserName(log.getChangedBy().getName());
        }

        return dto;
    }
}
