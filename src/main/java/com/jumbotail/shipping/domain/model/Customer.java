package com.jumbotail.shipping.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Customer {
    Long id;
    String name;
    String phone;
    Double lat;
    Double lng;
    String gstNumber;
    String pincode;
    String tier;
    Double creditLimit;
    String preferredDeliverySlot;
    Boolean isActive;
}
