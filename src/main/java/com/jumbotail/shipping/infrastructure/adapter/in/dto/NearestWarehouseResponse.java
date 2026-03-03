package com.jumbotail.shipping.infrastructure.adapter.in.dto;

import com.jumbotail.shipping.domain.model.Warehouse;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class NearestWarehouseResponse {
    Long warehouseId;
    String warehouseName;
    Double lat;
    Double lng;
    String pincode;
    String operatingHours;
    String contactNumber;

    public static NearestWarehouseResponse from(Warehouse warehouse) {
        return NearestWarehouseResponse.builder()
                .warehouseId(warehouse.getId())
                .warehouseName(warehouse.getName())
                .lat(warehouse.getLat())
                .lng(warehouse.getLng())
                .pincode(warehouse.getPincode())
                .operatingHours(warehouse.getOperatingHours())
                .contactNumber(warehouse.getContactNumber())
                .build();
    }
}
