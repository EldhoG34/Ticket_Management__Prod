package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> findAll();
    Category findById(int id);
    Category createCategory(Category temp);
    void deleteCategory(int id);
    boolean existsById(int id);
}
