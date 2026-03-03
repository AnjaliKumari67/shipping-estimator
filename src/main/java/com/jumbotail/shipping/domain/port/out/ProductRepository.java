package com.jumbotail.shipping.domain.port.out;

import com.jumbotail.shipping.domain.model.Product;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(Long id);
}
