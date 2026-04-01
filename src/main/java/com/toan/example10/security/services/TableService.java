package com.toan.example10.security.services;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.toan.example10.entity.TableEntity;
import com.toan.example10.entity.enums.Status;
import com.toan.example10.repository.TableRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class TableService {

    @Autowired
    private TableRepository tableRepo;

    // ✅ Lấy toàn bộ bàn
    public List<TableEntity> getAll() {
        return tableRepo.findAll();
    }

    // ✅ Lấy bàn theo ID
    public TableEntity getById(Long id) {
        return tableRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bàn có ID " + id));
    }

    // ✅ Thêm mới bàn
    public TableEntity create(TableEntity table) {
        // kiểm tra số bàn trùng
        if (tableRepo.findByNumber(table.getNumber()).isPresent()) {
            throw new IllegalArgumentException("Bàn số " + table.getNumber() + " đã tồn tại!");
        }

        table.setCreatedAt(LocalDateTime.now());
        table.setUpdatedAt(LocalDateTime.now());

        // Nếu status chưa có → đặt mặc định là FREE
        if (table.getStatus() == null) {
            table.setStatus(Status.FREE);
        }

        return tableRepo.save(table);
    }

    // ✅ Cập nhật bàn
    public TableEntity update(Long id, TableEntity table) {
        TableEntity existing = tableRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bàn có ID " + id));

        // Kiểm tra trùng số bàn (nếu đổi số)
        tableRepo.findByNumber(table.getNumber()).ifPresent(dup -> {
            if (!dup.getId().equals(id)) {
                throw new IllegalArgumentException("Số bàn " + table.getNumber() + " đã tồn tại!");
            }
        });

        existing.setNumber(table.getNumber());
        existing.setCapacity(table.getCapacity());
        existing.setStatus(table.getStatus() != null ? table.getStatus() : existing.getStatus());
        existing.setUpdatedAt(LocalDateTime.now());

        return tableRepo.save(existing);
    }

    // ✅ Xóa bàn
    public void delete(Long id) {
        if (!tableRepo.existsById(id)) {
            throw new EntityNotFoundException("Không tìm thấy bàn có ID " + id);
        }
        tableRepo.deleteById(id);
    }
}
