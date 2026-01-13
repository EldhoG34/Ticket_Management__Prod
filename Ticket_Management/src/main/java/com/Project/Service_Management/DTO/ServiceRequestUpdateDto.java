package com.Project.Service_Management.DTO;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRequestUpdateDto {
    @Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters")
    private String title;

    @Size(min = 5, max = 200, message = "Description must be between 5 and 200 characters")
    private String description;
    
    // Note: Only title and description can be updated by the creator
    // Status, priority, and category can only be changed by admins/managers
}
