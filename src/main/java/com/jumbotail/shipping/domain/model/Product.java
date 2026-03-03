package com.jumbotail.shipping.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Product {
    Long id;
    String name;
    Double price;
    Double weightKg;
    Double lengthCm;
    Double widthCm;
    Double heightCm;
    String hsnCode;
    String category;
    Boolean isPerishable;
    Boolean isFragile;
    Double mrp;
    Integer minOrderQuantity;
    Long sellerId;
}
