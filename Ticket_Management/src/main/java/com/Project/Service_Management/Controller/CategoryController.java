package com.Project.Service_Management.Controller;

import com.Project.Service_Management.Entity.Category;
import com.Project.Service_Management.Entity.Role;
import com.Project.Service_Management.Exception.ResourceNotFoundException;
import com.Project.Service_Management.Service.CategoryService;
import com.Project.Service_Management.Service.RoleService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("api/category")
public class CategoryController {

    private CategoryService categoryService;

    @GetMapping
    public List<Category> getAllCategories(){
            return  categoryService.findAll();
    }


    @GetMapping("{id}")
    public Category getCategoryById(@PathVariable int id) {
        return categoryService.findById(id);
    }

    @PostMapping
    public Category createCategory(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        Category temp = new Category(name);
        return categoryService.createCategory(temp);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable int id) {
        if (!categoryService.existsById(id)) {
            throw new ResourceNotFoundException("Category not found with id: " + id);
        }
        categoryService.deleteCategory(id);
    }

}
