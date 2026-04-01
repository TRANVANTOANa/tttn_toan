// package com.toan.example10.service.impl;

// import lombok.AllArgsConstructor;
// import org.springframework.stereotype.Service;
// import com.toan.example10.entity.Category;
// import com.toan.example10.service.CategoryService;
// import com.toan.example10.repository.CategoryRepository;

// import java.util.List;
// import java.util.Optional;

// @Service
// @AllArgsConstructor
// public class CategoryServiceImpl implements CategoryService {

//     private final CategoryRepository categoryRepository;

//     @Override
//     public Category createCategory(Category category) {
//         return categoryRepository.save(category);
//     }

//     @Override
//     public Optional<Category> getCategoryById(Long categoryId) {
//         return categoryRepository.findById(categoryId);
//     }

//     @Override
//     public List<Category> getAllCategories() {
//         return categoryRepository.findAll();
//     }

//     @Override
//     public Category updateCategory(Category category) {
//         Optional<Category> optionalCategory = categoryRepository.findById(category.getId());

//         if (optionalCategory.isPresent()) {
//             Category existingCategory = optionalCategory.get();
//             existingCategory.setTitle(category.getTitle());
//             existingCategory.setDescription(category.getDescription());
//             existingCategory.setPhoto(category.getPhoto());
//             return categoryRepository.save(existingCategory);
//         }
//         return null;
//     }

//     @Override
//     public void deleteCategory(Long categoryId) {
//         categoryRepository.deleteById(categoryId);
//     }
// }
