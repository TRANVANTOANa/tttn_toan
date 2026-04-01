package com.toan.example10.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Lob
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne
    @JoinColumn(name = "category_id")
    @JsonIgnoreProperties("products") // Tránh vòng lặp nếu Category chứa products
    private Category category;

    private String imageUrl;

    private Integer stockQuantity = 0;

    private Boolean isActive = true;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToMany(mappedBy = "products")
    @JsonIgnoreProperties("promotions")
    private List<Promotion> promotions = new ArrayList<>();

    // Constructor hỗ trợ deserialize từ JSON với id của category
    public Product(Long id, String name, BigDecimal price, Integer stockQuantity, Boolean isActive) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity != null ? stockQuantity : 0;
        this.isActive = isActive != null ? isActive : true;
    }
}