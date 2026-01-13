package com.Project.Service_Management.DTO;

import com.Project.Service_Management.Entity.AuditActions;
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
}
