package com.toan.example10.security.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.toan.example10.entity.OrderItem;
import com.toan.example10.repository.OrderItemRepository;
import com.toan.example10.repository.OrderRepository;
import com.toan.example10.repository.ProductRepository;

@Service
public class OrderItemService {
    @Autowired
    private OrderItemRepository itemRepo;
    @Autowired
    private ProductRepository productRepo;
    @Autowired
    private OrderRepository orderRepo;

    public List<OrderItem> getAll() {
        return itemRepo.findAll();
    }

    public OrderItem create(OrderItem item) {
        item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        item.setCreatedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());
        return itemRepo.save(item);
    }

    public OrderItem update(Long id, OrderItem item) {
        OrderItem existing = itemRepo.findById(id).orElseThrow();
        existing.setProduct(item.getProduct());
        existing.setQuantity(item.getQuantity());
        existing.setPrice(item.getPrice());
        existing.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        existing.setUpdatedAt(LocalDateTime.now());
        return itemRepo.save(existing);
    }

    public void delete(Long id) {
        itemRepo.deleteById(id);
    }
}
