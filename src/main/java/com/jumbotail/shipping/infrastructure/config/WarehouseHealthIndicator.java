package com.jumbotail.shipping.infrastructure.config;

import com.jumbotail.shipping.domain.port.out.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("warehouseAvailability")
@RequiredArgsConstructor
public class WarehouseHealthIndicator implements HealthIndicator {

    private final WarehouseRepository warehouseRepository;

    @Override
    public Health health() {
        try {
            long activeCount = warehouseRepository.countActive();
            if (activeCount > 0) {
                return Health.up()
                        .withDetail("activeWarehouses", activeCount)
                        .withDetail("status", "All warehouses operational")
                        .build();
            } else {
                return Health.down()
                        .withDetail("activeWarehouses", 0)
                        .withDetail("status", "No active warehouses available")
                        .build();
            }
        } catch (Exception ex) {
            return Health.down()
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }
}
