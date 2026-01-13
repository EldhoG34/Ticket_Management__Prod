package com.Project.Service_Management.DTO;

import com.Project.Service_Management.Entity.Priority;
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
}

