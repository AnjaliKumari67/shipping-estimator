package com.jumbotail.shipping.infrastructure.adapter.in.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ShippingChargeResponse {
    double shippingCharge;
    String transportMode;
    double distanceKm;
    int estimatedDeliveryDays;
    String deliverySpeed;
}
