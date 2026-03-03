package com.jumbotail.shipping.application;

import com.jumbotail.shipping.domain.exception.CustomerNotFoundException;
import com.jumbotail.shipping.domain.exception.InvalidDeliverySpeedException;
import com.jumbotail.shipping.domain.exception.ProductNotFoundException;
import com.jumbotail.shipping.domain.exception.WarehouseNotFoundException;
import com.jumbotail.shipping.domain.model.Customer;
import com.jumbotail.shipping.domain.model.Product;
import com.jumbotail.shipping.domain.model.Warehouse;
import com.jumbotail.shipping.domain.port.in.ShippingUseCase;
import com.jumbotail.shipping.domain.port.in.WarehouseUseCase;
import com.jumbotail.shipping.domain.port.out.CustomerRepository;
import com.jumbotail.shipping.domain.port.out.ProductRepository;
import com.jumbotail.shipping.domain.port.out.WarehouseRepository;
import com.jumbotail.shipping.domain.service.GeoCalculator;
import com.jumbotail.shipping.domain.strategy.TransportStrategy;
import com.jumbotail.shipping.domain.strategy.TransportStrategyFactory;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.FullShippingResponse;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.ShippingChargeResponse;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.ShippingRequest;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShippingServiceImpl implements ShippingUseCase {

    private static final double BASE_CHARGE = 10.0;
    private static final double EXPRESS_SURCHARGE_PER_KG = 1.2;

    private final WarehouseRepository warehouseRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final WarehouseUseCase warehouseUseCase;

    @Override
    @Cacheable(value = "shippingCharge", key = "#warehouseId + '_' + #customerId + '_' + #deliverySpeed")
    @RateLimiter(name = "shippingService")
    public ShippingChargeResponse calculateFromWarehouse(Long warehouseId, Long customerId, String deliverySpeed) {
        log.info("Calculating shipping: warehouseId={}, customerId={}, speed={}", warehouseId, customerId, deliverySpeed);

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new WarehouseNotFoundException("Warehouse not found: " + warehouseId));

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

        double distanceKm = GeoCalculator.haversineDistance(
                warehouse.getLat(), warehouse.getLng(),
                customer.getLat(), customer.getLng()
        );

        TransportStrategy strategy = TransportStrategyFactory.selectStrategy(distanceKm);
        double transportCharge = strategy.calculateCharge(distanceKm, 1.0);
        double total = computeTotal(deliverySpeed, 1.0, transportCharge);
        int eta = computeEta(deliverySpeed, strategy.getEstimatedDays(distanceKm));

        return ShippingChargeResponse.builder()
                .shippingCharge(round(total))
                .transportMode(strategy.getModeName())
                .distanceKm(round(distanceKm))
                .estimatedDeliveryDays(eta)
                .deliverySpeed(deliverySpeed.toLowerCase())
                .build();
    }

    @Override
    @RateLimiter(name = "shippingService")
    public FullShippingResponse calculateFull(ShippingRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + request.getProductId()));

        Warehouse warehouse = warehouseUseCase.findNearestWarehouse(request.getSellerId(), request.getProductId());

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + request.getCustomerId()));

        double distanceKm = GeoCalculator.haversineDistance(
                warehouse.getLat(), warehouse.getLng(),
                customer.getLat(), customer.getLng()
        );

        double weightKg = product.getWeightKg() != null ? product.getWeightKg() : 1.0;
        TransportStrategy strategy = TransportStrategyFactory.selectStrategy(distanceKm);
        double transportCharge = strategy.calculateCharge(distanceKm, weightKg);
        double total = computeTotal(request.getDeliverySpeed(), weightKg, transportCharge);
        int eta = computeEta(request.getDeliverySpeed(), strategy.getEstimatedDays(distanceKm));

        ShippingChargeResponse charge = ShippingChargeResponse.builder()
                .shippingCharge(round(total))
                .transportMode(strategy.getModeName())
                .distanceKm(round(distanceKm))
                .estimatedDeliveryDays(eta)
                .deliverySpeed(request.getDeliverySpeed().toLowerCase())
                .build();

        return FullShippingResponse.of(charge, warehouse);
    }

    @Override
    public List<FullShippingResponse> calculateBulk(List<ShippingRequest> requests) {
        return requests.stream()
                .map(this::calculateFull)
                .toList();
    }

    private double computeTotal(String speed, double weightKg, double transportCharge) {
        return switch (speed.toLowerCase()) {
            case "standard" -> BASE_CHARGE + transportCharge;
            case "express" -> BASE_CHARGE + (EXPRESS_SURCHARGE_PER_KG * weightKg) + transportCharge;
            default -> throw new InvalidDeliverySpeedException("Unsupported delivery speed: " + speed);
        };
    }

    private int computeEta(String speed, int baseDays) {
        return speed.equalsIgnoreCase("express") ? baseDays : baseDays + 2;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
