package com.toan.example10.security.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.toan.example10.entity.Order;
import com.toan.example10.entity.OrderItem;
import com.toan.example10.repository.OrderRepository;

@Service
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepo;

    @Transactional(readOnly = true)
    public List<Order> getAll() {
        logger.info("Fetching all orders");
        return orderRepo.findAll();
    }

    @Transactional(readOnly = true)
    public Order getById(Long id) {
        logger.info("Fetching order by id: {}", id);
        return orderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + id));
    }

    @Transactional
    public Order create(Order order) {
        logger.info("Creating order with table: {}", order.getTable());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        if (order.getItems() != null) {
            order.getItems().forEach(item -> {
                item.setOrder(order);
                item.setSubtotal(calculateSubtotal(item));
                item.setCreatedAt(LocalDateTime.now());
                item.setUpdatedAt(LocalDateTime.now());
            });
        } else {
            order.setItems(List.of());
        }

        order.setTotalAmount(calculateTotalAmount(order.getItems()));
        return orderRepo.save(order);
    }

    @Transactional
    public Order update(Long id, Order order) {
        logger.info("Updating order with id: {}", id);
        Order existing = orderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + id));

        existing.setTable(order.getTable());
        existing.setEmployee(order.getEmployee());
        existing.setStatus(order.getStatus());
        existing.setPromotion(order.getPromotion());
        existing.setNotes(order.getNotes());
        existing.setUpdatedAt(LocalDateTime.now());

        if (order.getItems() != null) {
            List<OrderItem> currentItems = existing.getItems();
            existing.getItems().clear();

            order.getItems().forEach(item -> {
                item.setOrder(existing);
                item.setSubtotal(calculateSubtotal(item));
                item.setCreatedAt(LocalDateTime.now());
                item.setUpdatedAt(LocalDateTime.now());
                existing.getItems().add(item);
            });

            currentItems.forEach(item -> {
                if (!order.getItems().contains(item)) {
                    item.setOrder(null);
                }
            });
        } else {
            existing.setItems(List.of());
        }

        existing.setTotalAmount(calculateTotalAmount(existing.getItems()));
        return orderRepo.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        logger.info("Deleting order with id: {}", id);
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + id));
        orderRepo.delete(order);
    }

    private BigDecimal calculateSubtotal(OrderItem item) {
        if (item.getPrice() == null || item.getQuantity() == null) {
            throw new IllegalArgumentException("Price or quantity cannot be null");
        }
        return item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    }

    private BigDecimal calculateTotalAmount(List<OrderItem> items) {
        return items != null ? items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
    }
}
