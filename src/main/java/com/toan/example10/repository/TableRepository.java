package com.toan.example10.repository;

import com.toan.example10.entity.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<TableEntity, Long> {
    // 🔍 Dùng để kiểm tra số bàn trùng khi tạo mới hoặc cập nhật
    Optional<TableEntity> findByNumber(Integer number);
}
