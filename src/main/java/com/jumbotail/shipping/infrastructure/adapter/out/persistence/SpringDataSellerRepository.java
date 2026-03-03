package com.jumbotail.shipping.infrastructure.adapter.out.persistence;

import com.jumbotail.shipping.infrastructure.adapter.out.persistence.entity.SellerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataSellerRepository extends JpaRepository<SellerEntity, Long> {
}
