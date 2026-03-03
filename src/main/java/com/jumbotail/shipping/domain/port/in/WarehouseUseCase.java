package com.jumbotail.shipping.domain.port.in;

import com.jumbotail.shipping.domain.model.Warehouse;

public interface WarehouseUseCase {
    Warehouse findNearestWarehouse(Long sellerId, Long productId);
}
