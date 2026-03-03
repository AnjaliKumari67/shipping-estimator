package com.jumbotail.shipping.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Seller {
    Long id;
    String name;
    String phone;
    Double lat;
    Double lng;
    String gstNumber;
    Double sellerRating;
    String pickupAvailabilityWindow;
    Boolean isActive;
}
