package com.toan.example10.controllers;

import com.toan.example10.entity.Promotion;
import com.toan.example10.security.services.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promotions")
@CrossOrigin(origins = "http://localhost:3002", maxAge = 3600) // Hỗ trợ CORS cho mọi nguồn
public class PromotionController {

    @Autowired
    private PromotionService promotionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<List<Promotion>> getAll() {
        try {
            return ResponseEntity.ok(promotionService.getAll());
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null); // Hoặc trả về thông báo lỗi cụ thể
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<?> create(@RequestBody Promotion promotion) {
        try {
            return ResponseEntity.ok(promotionService.create(promotion));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid input: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error creating promotion: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_MODERATOR', 'ROLE_ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Promotion promotion) {
        try {
            return ResponseEntity.ok(promotionService.update(id, promotion));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid input: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error updating promotion: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            promotionService.delete(id);
            return ResponseEntity.ok("Promotion deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid input: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error deleting promotion: " + e.getMessage());
        }
    }
}