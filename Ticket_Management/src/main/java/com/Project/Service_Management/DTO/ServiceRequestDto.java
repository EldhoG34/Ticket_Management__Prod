package com.Project.Service_Management.DTO;

import com.Project.Service_Management.Entity.Priority;
import com.Project.Service_Management.Entity.ServiceRequest;
import com.Project.Service_Management.Entity.Status;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)

public class ServiceRequestDto {
    private int id;
    private String title;
    private String description;
    private Status status;
    private Priority priority;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer createdById;
    private String createdByName;
    private Integer categoryId;
    private String categoryName;

    public static ServiceRequestDto convertToDto(ServiceRequest request) {
        ServiceRequestDto dto = new ServiceRequestDto();
        dto.setId(request.getId());
        dto.setTitle(request.getTitle());
        dto.setDescription(request.getDesc());
        dto.setStatus(request.getStatus());
        dto.setPriority(request.getPriority());
        dto.setCreatedAt(request.getCreatedAt());
        dto.setUpdatedAt(request.getUpdatedAt());

        // Set createdBy information
        if (request.getCreatedBy() != null) {
            dto.setCreatedById(request.getCreatedBy().getId());
            dto.setCreatedByName(request.getCreatedBy().getName());
        }

        // Set category information
        if (request.getCategory() != null) {
            dto.setCategoryId(request.getCategory().getId());
            dto.setCategoryName(request.getCategory().getName());
        }

        return dto;
    }
}

