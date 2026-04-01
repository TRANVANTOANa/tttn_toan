package com.toan.example10.security.services;

import com.toan.example10.entity.Category;
import com.toan.example10.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Optional<Category> getById(Long id) {
        return categoryRepository.findById(id);
    }

    public List<Category> getSubCategories(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Danh mục không tồn tại với ID: " + id));
        // Giả định sử dụng quan hệ parentCategory để lấy subcategories
        return categoryRepository.findAll().stream()
                .filter(c -> c.getParentCategory() != null && c.getParentCategory().getId().equals(id))
                .toList();
    }

    public Category create(Category category) {
        // Kiểm tra và gán parentCategory
        if (category.getParentCategory() != null && category.getParentCategory().getId() != null) {
            Category parent = categoryRepository.findById(category.getParentCategory().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Danh mục cha không tồn tại với ID: " + category.getParentCategory().getId()));
            category.setParentCategory(parent);
        }

        // Kiểm tra vòng lặp
        if (category.getParentCategory() != null && category.getParentCategory().getId() != null && category.getParentCategory().getId().equals(category.getId())) {
            throw new IllegalArgumentException("Danh mục không thể là cha của chính nó");
        }

        // Đặt thời gian tạo và cập nhật
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());

        return categoryRepository.save(category);
    }

    public Category update(Long id, Category category) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Danh mục không tồn tại với ID: " + id));

        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        existing.setImageUrl(category.getImageUrl());
        existing.setUpdatedAt(LocalDateTime.now());

        // Xử lý parentCategory
        if (category.getParentCategory() != null && category.getParentCategory().getId() != null) {
            Category parent = categoryRepository.findById(category.getParentCategory().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Danh mục cha không tồn tại với ID: " + category.getParentCategory().getId()));
            existing.setParentCategory(parent);
        } else {
            existing.setParentCategory(null);
        }

        // Kiểm tra vòng lặp
        if (existing.getParentCategory() != null && existing.getParentCategory().getId().equals(id)) {
            throw new IllegalArgumentException("Danh mục không thể là cha của chính nó");
        }

        return categoryRepository.save(existing);
    }

    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Danh mục không tồn tại với ID: " + id));
        if (!category.getProducts().isEmpty()) {
            throw new IllegalStateException("Không thể xóa danh mục có sản phẩm");
        }
        categoryRepository.delete(category);
    }
}