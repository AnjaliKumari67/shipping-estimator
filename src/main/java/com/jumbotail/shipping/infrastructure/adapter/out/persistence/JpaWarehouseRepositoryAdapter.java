package com.jumbotail.shipping.infrastructure.adapter.out.persistence;

import com.jumbotail.shipping.domain.model.Warehouse;
import com.jumbotail.shipping.domain.port.out.WarehouseRepository;
import com.jumbotail.shipping.shared.mapper.EntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaWarehouseRepositoryAdapter implements WarehouseRepository {

    private final SpringDataWarehouseRepository springDataRepo;
    private final EntityMapper mapper;

    @Override
    public Optional<Warehouse> findById(Long id) {
        return springDataRepo.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Warehouse> findAllActive() {
        return springDataRepo.findByIsActiveTrue().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long countActive() {
        return springDataRepo.countByIsActiveTrue();
    }
}
