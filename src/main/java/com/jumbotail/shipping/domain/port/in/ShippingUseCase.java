package com.jumbotail.shipping.domain.port.in;

import com.jumbotail.shipping.infrastructure.adapter.in.dto.FullShippingResponse;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.ShippingChargeResponse;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.ShippingRequest;

import java.util.List;

public interface ShippingUseCase {
    ShippingChargeResponse calculateFromWarehouse(Long warehouseId, Long customerId, String deliverySpeed);
    FullShippingResponse calculateFull(ShippingRequest request);
    List<FullShippingResponse> calculateBulk(List<ShippingRequest> requests);
}
