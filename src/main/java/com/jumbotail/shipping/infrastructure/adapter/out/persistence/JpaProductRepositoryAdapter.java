package com.jumbotail.shipping.infrastructure.adapter.out.persistence;

import com.jumbotail.shipping.domain.model.Product;
import com.jumbotail.shipping.domain.port.out.ProductRepository;
import com.jumbotail.shipping.shared.mapper.EntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaProductRepositoryAdapter implements ProductRepository {

    private final SpringDataProductRepository springDataRepo;
    private final EntityMapper mapper;

    @Override
    public Optional<Product> findById(Long id) {
        return springDataRepo.findById(id).map(mapper::toDomain);
    }
}
