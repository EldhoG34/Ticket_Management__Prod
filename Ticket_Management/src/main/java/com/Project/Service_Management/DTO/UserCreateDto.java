package com.Project.Service_Management.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateDto {

    @NotBlank(message="Name is required")
    @Size(min=2,max = 100,message = "Name must be between 2-100 characters")
    private String name;

    @NotBlank(message="Email cannot be blank")
    @Email(message="Email should be valid")
    private String email;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 5,max = 20)
    private String password;

}
