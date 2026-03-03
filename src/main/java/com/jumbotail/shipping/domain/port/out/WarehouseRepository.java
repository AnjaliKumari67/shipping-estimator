package com.jumbotail.shipping.domain.port.out;

import com.jumbotail.shipping.domain.model.Warehouse;

import java.util.List;
import java.util.Optional;

public interface WarehouseRepository {
    Optional<Warehouse> findById(Long id);
    List<Warehouse> findAllActive();
    long countActive();
}
