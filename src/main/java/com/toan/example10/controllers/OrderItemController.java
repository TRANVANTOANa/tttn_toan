package com.toan.example10.controllers;

import com.toan.example10.entity.OrderItem;
import com.toan.example10.security.services.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/order-items")
public class OrderItemController {
    @Autowired
    private OrderItemService itemService;

    @GetMapping
    public List<OrderItem> getAll() {
        return itemService.getAll();
    }

    @PostMapping
    public OrderItem create(@RequestBody OrderItem item) {
        return itemService.create(item);
    }

    @PutMapping("/{id}")
    public OrderItem update(@PathVariable Long id, @RequestBody OrderItem item) {
        return itemService.update(id, item);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        itemService.delete(id);
    }
}
