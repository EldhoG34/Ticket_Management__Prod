package com.Project.Service_Management.DTO;

import com.Project.Service_Management.Entity.Priority;
import com.Project.Service_Management.Entity.RequestAssignment;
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

    public static RequestAssignmentDto convertToDto(RequestAssignment assignment) {
        RequestAssignmentDto dto = new RequestAssignmentDto();
        dto.setId(assignment.getId());
        dto.setAssignedAt(assignment.getAssignedAt());

        if (assignment.getServiceRequest() != null) {
            ServiceRequest sr = assignment.getServiceRequest();
            dto.setTitle(sr.getTitle());
            dto.setStatus(sr.getStatus());
            dto.setPriority(sr.getPriority());
            dto.setCreatedAt(sr.getCreatedAt());

            if (sr.getCreatedBy() != null) {
                dto.setCreatedByName(sr.getCreatedBy().getName());
            }
        }

        if (assignment.getAssignedTo() != null) {
            dto.setAssignedTo(assignment.getAssignedTo().getName());
        }

        if (assignment.getAssignedBy() != null) {
            dto.setAssignedBy(assignment.getAssignedBy().getName());
        }

        return dto;
    }
}
