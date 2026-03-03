package com.jumbotail.shipping.infrastructure.adapter.out.persistence;

import com.jumbotail.shipping.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCustomerRepository extends JpaRepository<CustomerEntity, Long> {
}
