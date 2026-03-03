package com.jumbotail.shipping.infrastructure.adapter.out.persistence;

import com.jumbotail.shipping.infrastructure.adapter.out.persistence.entity.WarehouseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataWarehouseRepository extends JpaRepository<WarehouseEntity, Long> {
    List<WarehouseEntity> findByIsActiveTrue();
    long countByIsActiveTrue();
}
