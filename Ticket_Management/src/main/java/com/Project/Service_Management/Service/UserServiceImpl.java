package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.User;
import com.Project.Service_Management.Repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.Project.Service_Management.Security.DemoSecurityConfig.*;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class UserServiceImpl implements UserService{
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;


    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public List<User> findAll(String sortBy, String sortOrder) {
        sortBy = sortBy != null ? sortBy.trim().replaceAll("^['\"]|['\"]$", "") : "createdAt";
        
        String actualSort = mapSortFieldToEntityPath(sortBy);
        Sort.Direction direction = "desc".equalsIgnoreCase(sortOrder) 
            ? Sort.Direction.DESC 
            : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, actualSort);
        
        return userRepository.findAll(sort);
    }

    /**
     * Maps user-friendly sort field names to actual entity field paths
     */
    private String mapSortFieldToEntityPath(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return "createdAt";
        }
        
        return switch (sortBy.toLowerCase()) {
            case "id" -> "id";
            case "name" -> "name";
            case "email" -> "email";
            case "createdat", "created_at", "created" -> "createdAt";
            case "active" -> "active";
            default -> "createdAt"; // Default fallback
        };
    }

    @Override
    public User findById(int id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public User createUser(User temp) {
        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(temp.getPassword());
        temp.setPassword(hashedPassword);
        return userRepository.save(temp);
    }

    @Override
    public void deleteUser(int id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("User not found with id: " + id);
        }
    }

    @Override
    public boolean existsById(int id) {
       return userRepository.existsById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
