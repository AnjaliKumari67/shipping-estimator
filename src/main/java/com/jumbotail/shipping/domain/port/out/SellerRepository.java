package com.jumbotail.shipping.domain.port.out;

import com.jumbotail.shipping.domain.model.Seller;

import java.util.Optional;

public interface SellerRepository {
    Optional<Seller> findById(Long id);
}
