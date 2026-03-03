package com.jumbotail.shipping.infrastructure.adapter.in.dto;

import com.jumbotail.shipping.domain.model.Warehouse;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FullShippingResponse {
    Long warehouseId;
    String warehouseName;
    double shippingCharge;
    String transportMode;
    double distanceKm;
    int estimatedDeliveryDays;
    String deliverySpeed;

    public static FullShippingResponse of(ShippingChargeResponse charge, Warehouse warehouse) {
        return FullShippingResponse.builder()
                .warehouseId(warehouse.getId())
                .warehouseName(warehouse.getName())
                .shippingCharge(charge.getShippingCharge())
                .transportMode(charge.getTransportMode())
                .distanceKm(charge.getDistanceKm())
                .estimatedDeliveryDays(charge.getEstimatedDeliveryDays())
                .deliverySpeed(charge.getDeliverySpeed())
                .build();
    }
}
