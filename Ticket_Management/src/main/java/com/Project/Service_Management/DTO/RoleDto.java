package com.Project.Service_Management.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Setter;

@Data

public class RoleDto {
    private int id;

    @NotBlank(message = "Name cannot be blank")
    @Size(min=5,max=20,message = "Role name should have size of 5-20")
    private String name;

}
