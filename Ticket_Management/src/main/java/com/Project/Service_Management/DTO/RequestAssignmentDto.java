package com.Project.Service_Management.DTO;

import com.Project.Service_Management.Entity.Priority;
import com.Project.Service_Management.Entity.ServiceRequest;
import com.Project.Service_Management.Entity.Status;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RequestAssignmentDto {

    private int id;
    private LocalDateTime assignedAt;
    private String title;
    private Status status;
    private Priority priority;
    private LocalDateTime createdAt;
    private String createdByName;
    private String assignedTo;
    private String assignedBy;
}
