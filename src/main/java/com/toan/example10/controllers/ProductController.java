package com.toan.example10.controllers;

import com.toan.example10.entity.Product;
import com.toan.example10.security.services.ProductService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*", maxAge = 3600) // Thêm maxAge để cache preflight
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductService productService;

    // Lấy tất cả sản phẩm
    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<List<Product>> getAllProducts() {
        logger.info("Fetching all products");
        try {
            List<Product> products = productService.getAll();
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("Error fetching products: ", e);
            return ResponseEntity.status(500).body(null);
        }
    }

    // Lấy sản phẩm theo ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        logger.info("Fetching product with id: {}", id);
        return productService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Thêm sản phẩm mới
    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<?> createProduct(@Valid @RequestBody Product product) {
        logger.info("Creating new product: {}", product.getName());
        try {
            Product created = productService.create(product);
            return ResponseEntity.ok(created);
        } catch (EntityNotFoundException e) {
            logger.error("Invalid data for product creation: ", e);
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            logger.error("Server error during product creation: ", e);
            return ResponseEntity.status(500).body(createErrorResponse(e.getMessage()));
        }
    }

    // Cập nhật sản phẩm
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @Valid @RequestBody Product product) {
        logger.info("Updating product with id: {}", id);
        try {
            Product updated = productService.update(id, product);
            return ResponseEntity.ok(updated);
        } catch (EntityNotFoundException e) {
            logger.error("Product not found for update: ", e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Server error during product update: ", e);
            return ResponseEntity.status(500).body(createErrorResponse(e.getMessage()));
        }
    }

    // Xóa sản phẩm
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        logger.info("Deleting product with id: {}", id);
        try {
            productService.delete(id);
            return ResponseEntity.ok().build();
        } catch (EntityNotFoundException e) {
            logger.error("Product not found for deletion: ", e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Server error during product deletion: ", e);
            return ResponseEntity.status(500).body(createErrorResponse(e.getMessage()));
        }
    }

    // Hàm tạo response lỗi thống nhất
    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "ServerError");
        error.put("message", message);
        return error;
    }
}