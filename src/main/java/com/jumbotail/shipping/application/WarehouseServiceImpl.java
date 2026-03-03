package com.jumbotail.shipping.application;

import com.jumbotail.shipping.domain.exception.SellerNotFoundException;
import com.jumbotail.shipping.domain.exception.WarehouseNotFoundException;
import com.jumbotail.shipping.domain.model.Seller;
import com.jumbotail.shipping.domain.model.Warehouse;
import com.jumbotail.shipping.domain.port.in.WarehouseUseCase;
import com.jumbotail.shipping.domain.port.out.SellerRepository;
import com.jumbotail.shipping.domain.port.out.WarehouseRepository;
import com.jumbotail.shipping.domain.service.GeoCalculator;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseServiceImpl implements WarehouseUseCase {

    private final WarehouseRepository warehouseRepository;
    private final SellerRepository sellerRepository;

    @Override
    @Cacheable(value = "nearestWarehouse", key = "#sellerId + '_' + #productId")
    @CircuitBreaker(name = "warehouseService", fallbackMethod = "nearestWarehouseFallback")
    public Warehouse findNearestWarehouse(Long sellerId, Long productId) {
        log.info("Finding nearest warehouse for sellerId={}, productId={}", sellerId, productId);

        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new SellerNotFoundException("Seller not found: " + sellerId));

        List<Warehouse> activeWarehouses = warehouseRepository.findAllActive();

        if (activeWarehouses.isEmpty()) {
            throw new WarehouseNotFoundException("No active warehouses available");
        }

        return activeWarehouses.stream()
                .min(Comparator.comparingDouble(w ->
                        GeoCalculator.haversineDistance(
                                seller.getLat(), seller.getLng(),
                                w.getLat(), w.getLng()
                        )
                ))
                .orElseThrow(() -> new WarehouseNotFoundException("Unable to determine nearest warehouse"));
    }

    public Warehouse nearestWarehouseFallback(Long sellerId, Long productId, Throwable ex) {
        // Pass through known domain exceptions so they are handled correctly by the GlobalExceptionHandler
        if (ex instanceof SellerNotFoundException) throw (SellerNotFoundException) ex;
        if (ex instanceof WarehouseNotFoundException) throw (WarehouseNotFoundException) ex;
        log.error("Circuit breaker triggered for warehouse lookup sellerId={}: {}", sellerId, ex.getMessage());
        throw new WarehouseNotFoundException("Warehouse service temporarily unavailable. Please retry shortly.");
    }
}
