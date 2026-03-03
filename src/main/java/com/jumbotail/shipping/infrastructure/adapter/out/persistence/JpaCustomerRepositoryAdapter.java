package com.jumbotail.shipping.infrastructure.adapter.out.persistence;

import com.jumbotail.shipping.domain.model.Customer;
import com.jumbotail.shipping.domain.port.out.CustomerRepository;
import com.jumbotail.shipping.shared.mapper.EntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaCustomerRepositoryAdapter implements CustomerRepository {

    private final SpringDataCustomerRepository springDataRepo;
    private final EntityMapper mapper;

    @Override
    public Optional<Customer> findById(Long id) {
        return springDataRepo.findById(id).map(mapper::toDomain);
    }
}
