package com.jumbotail.shipping.domain.port.out;

import com.jumbotail.shipping.domain.model.Customer;

import java.util.Optional;

public interface CustomerRepository {
    Optional<Customer> findById(Long id);
}
