package com.toan.example10.security.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.toan.example10.entity.Bill;
import com.toan.example10.entity.Order;
import com.toan.example10.repository.BillRepository;
import com.toan.example10.repository.OrderRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class BillService {

    @Autowired
    private BillRepository billRepo;

    @Autowired
    private OrderRepository orderRepo;

    public List<Bill> getAll() {
        return billRepo.findAll();
    }

    public Bill getById(Long id) {
        return billRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Bill not found with id " + id));
    }

    // ✅ Tạo mới bill — kiểm tra trùng order_id
    public Bill create(Bill bill) {
        if (bill.getOrder() == null || bill.getOrder().getId() == null) {
            throw new EntityNotFoundException("Order is required");
        }

        Order order = orderRepo.findById(bill.getOrder().getId())
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        Bill existing = billRepo.findByOrderId(order.getId()).orElse(null);
        if (existing != null) {
            throw new IllegalArgumentException("Bill for this order already exists (id=" + existing.getId() + ")");
        }

        bill.setOrder(order);
        bill.setCreatedAt(LocalDateTime.now());
        bill.setIssuedAt(LocalDateTime.now());
        bill.setUpdatedAt(LocalDateTime.now());

        return billRepo.save(bill);
    }

    // ✅ Update bill theo ID (PUT)
    public Bill update(Long id, Bill bill) {
        Bill existing = billRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Bill not found with id " + id));

        existing.setTotalAmount(bill.getTotalAmount());
        existing.setPaymentMethod(bill.getPaymentMethod());
        existing.setPaymentStatus(bill.getPaymentStatus());
        existing.setUpdatedAt(LocalDateTime.now());

        if (bill.getOrder() != null && bill.getOrder().getId() != null) {
            Order order = orderRepo.findById(bill.getOrder().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Order not found"));
            existing.setOrder(order);
        }

        return billRepo.save(existing);
    }

    public void delete(Long id) {
        if (!billRepo.existsById(id)) {
            throw new EntityNotFoundException("Bill not found with id " + id);
        }
        billRepo.deleteById(id);
    }
}
