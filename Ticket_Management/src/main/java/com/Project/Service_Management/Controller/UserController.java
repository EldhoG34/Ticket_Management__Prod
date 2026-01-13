package com.Project.Service_Management.Controller;

import com.Project.Service_Management.DTO.RoleDto;
import com.Project.Service_Management.DTO.ServiceRequestDto;
import com.Project.Service_Management.DTO.UserCreateDto;
import com.Project.Service_Management.DTO.UserDto;
import com.Project.Service_Management.Entity.User;
import com.Project.Service_Management.Exception.ResourceNotFoundException;
import com.Project.Service_Management.Service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.HashSet;
import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("api/users")
public class UserController {

    private UserService userService;

    @GetMapping
    public List<UserDto> getAllUsers() {
         List<User> temp=userService.findAll();
         return temp.stream().map(this::convertToDto).toList();
    }

    @GetMapping("{id}")
    public UserDto getUserById(@PathVariable int id) {
        User temp= userService.findById(id);
        if(temp==null)
            throw  new ResourceNotFoundException("User with given id not found!!");
        return convertToDto(temp);

    }

    @PostMapping
    public UserDto createUser(@Valid @RequestBody UserCreateDto body) {
        User temp = new User(body.getName(),body.getEmail(),body.getPassword());
        User user = userService.createUser(temp);
        return convertToDto(user);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable int id) {

        if (!userService.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userService.deleteUser(id);
    }

    private UserDto convertToDto(User user){
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setActive(user.isActive());
        dto.setCreatedAt(user.getCreatedAt());
        var templist=user.getRoles().stream().map(role->{
            RoleDto tempDto=new RoleDto();
            tempDto.setId(role.getId());
            tempDto.setName(role.getName());
            return tempDto;
        }).toList();
        dto.setRoles(new HashSet<>(templist));
        var tempserviceslist=user.getServiceRequests().stream().map(service->{
            ServiceRequestDto tempDto=new ServiceRequestDto();
            tempDto.setId(service.getId());
            tempDto.setTitle(service.getTitle());
            tempDto.setDescription(service.getDesc());
            tempDto.setCreatedAt(service.getCreatedAt());
            if (service.getCategory() != null) {
                tempDto.setCategoryName(service.getCategory().getName());
            }
            return tempDto;
        }).toList();
        dto.setServices(new HashSet<>(tempserviceslist));
        return dto;
    }
}
