package com.jumbotail.shipping.infrastructure.adapter.out.persistence;

import com.jumbotail.shipping.infrastructure.adapter.out.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductRepository extends JpaRepository<ProductEntity, Long> {
}
