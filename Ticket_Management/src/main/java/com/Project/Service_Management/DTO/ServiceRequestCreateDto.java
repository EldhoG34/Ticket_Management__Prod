package com.Project.Service_Management.DTO;

import com.Project.Service_Management.Entity.Priority;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRequestCreateDto {

    @NotBlank(message = "Title cannot be Blank")
    @Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters")
    private String title;

    @NotBlank(message = "Description cannot be Blank")
    @Size(min = 5, max = 200, message = "Description must be between 5 and 200 characters")
    private String description;


    private Priority priority;

    @NotNull(message = "Created User ID is required")
    @Min(value = 1, message = "User ID must be positive")
    private Integer createdById;

    @NotNull(message = "Category ID is required")
    @Min(value = 1, message = "Category ID must be positive")
    private Integer categoryId;
}

