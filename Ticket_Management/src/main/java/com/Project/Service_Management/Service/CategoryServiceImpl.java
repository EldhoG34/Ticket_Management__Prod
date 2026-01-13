package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.Category;
import com.Project.Service_Management.Entity.Role;
import com.Project.Service_Management.Repository.CategoryRepository;
import com.Project.Service_Management.Repository.RoleRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService{
    private CategoryRepository categoryRepository;


    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Category findById(int id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @Override
    public Category createCategory(Category temp) {
        return categoryRepository.save(temp);
    }

    @Override
    public void deleteCategory(int id) {
        if (categoryRepository.existsById(id)) {
            categoryRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("Category not found with id: " + id);
        }
    }

    @Override
    public boolean existsById(int id) {
        return categoryRepository.existsById(id);
    }
}
