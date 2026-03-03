package com.jumbotail.shipping.infrastructure.adapter.out.persistence;

import com.jumbotail.shipping.domain.model.Seller;
import com.jumbotail.shipping.domain.port.out.SellerRepository;
import com.jumbotail.shipping.shared.mapper.EntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaSellerRepositoryAdapter implements SellerRepository {

    private final SpringDataSellerRepository springDataRepo;
    private final EntityMapper mapper;

    @Override
    public Optional<Seller> findById(Long id) {
        return springDataRepo.findById(id).map(mapper::toDomain);
    }
}
