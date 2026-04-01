package com.toan.example10.controllers;

import com.toan.example10.entity.Category;
import com.toan.example10.repository.CategoryRepository; // Thêm import này
import com.toan.example10.security.services.CategoryService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository; // Giữ nếu cần sử dụng

    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<List<Category>> getAllCategories() {
        try {
            return ResponseEntity.ok(categoryService.getAll());
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        return categoryService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/subcategories")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<List<Category>> getSubCategories(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(categoryService.getSubCategories(id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<?> createCategory(@RequestBody Category category) {
        try {
            if (category.getParentCategory() != null && category.getParentCategory().getId() != null) {
                Optional<Category> parent = categoryRepository.findById(category.getParentCategory().getId());
                if (parent.isPresent()) {
                    category.setParentCategory(parent.get());
                } else {
                    return ResponseEntity.badRequest().body("Danh mục cha không tồn tại với ID: " + category.getParentCategory().getId());
                }
            }

            if (category.getParentCategory() != null && category.getParentCategory().getId() != null && category.getParentCategory().getId().equals(category.getId())) {
                return ResponseEntity.badRequest().body("Danh mục không thể là cha của chính nó");
            }

            Category created = categoryService.create(category);
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getClass().getSimpleName());
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        try {
            if (category.getParentCategory() != null && category.getParentCategory().getId() != null) {
                Optional<Category> parent = categoryRepository.findById(category.getParentCategory().getId());
                if (parent.isPresent()) {
                    category.setParentCategory(parent.get());
                } else {
                    return ResponseEntity.badRequest().body("Danh mục cha không tồn tại với ID: " + category.getParentCategory().getId());
                }
            }

            if (category.getParentCategory() != null && category.getParentCategory().getId() != null && category.getParentCategory().getId().equals(id)) {
                return ResponseEntity.badRequest().body("Danh mục không thể là cha của chính nó");
            }

            Category updated = categoryService.update(id, category);
            return ResponseEntity.ok(updated);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getClass().getSimpleName());
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.delete(id);
            return ResponseEntity.ok().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getClass().getSimpleName());
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
}