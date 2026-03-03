package com.jumbotail.shipping.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Warehouse {
    Long id;
    String name;
    Double lat;
    Double lng;
    String pincode;
    Double capacityKg;
    String operatingHours;
    String contactNumber;
    Boolean isActive;
}
