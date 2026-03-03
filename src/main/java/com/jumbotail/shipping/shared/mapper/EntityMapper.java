package com.jumbotail.shipping.shared.mapper;

import com.jumbotail.shipping.domain.model.Customer;
import com.jumbotail.shipping.domain.model.Product;
import com.jumbotail.shipping.domain.model.Seller;
import com.jumbotail.shipping.domain.model.Warehouse;
import com.jumbotail.shipping.infrastructure.adapter.out.persistence.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface EntityMapper {

    Customer toDomain(CustomerEntity entity);

    Seller toDomain(SellerEntity entity);

    Warehouse toDomain(WarehouseEntity entity);

    @Mapping(target = "sellerId", source = "seller.id")
    Product toDomain(ProductEntity entity);
}
