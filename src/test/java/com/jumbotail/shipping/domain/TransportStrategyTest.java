package com.jumbotail.shipping.domain;

import com.jumbotail.shipping.domain.strategy.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class TransportStrategyTest {

    @Test
    void aeroplane_selectedForDistanceOver500km() {
        TransportStrategy strategy = TransportStrategyFactory.selectStrategy(600.0);
        assertThat(strategy.getModeName()).isEqualTo("AEROPLANE");
    }

    @Test
    void truck_selectedForDistanceBetween100And499km() {
        TransportStrategy strategy = TransportStrategyFactory.selectStrategy(250.0);
        assertThat(strategy.getModeName()).isEqualTo("TRUCK");
    }

    @Test
    void miniVan_selectedForDistanceBelow100km() {
        TransportStrategy strategy = TransportStrategyFactory.selectStrategy(50.0);
        assertThat(strategy.getModeName()).isEqualTo("MINI_VAN");
    }

    @ParameterizedTest(name = "distance={0}km, weight={1}kg => AEROPLANE charge Rs {2}")
    @CsvSource({
        "500.0, 1.0, 500.0",
        "1000.0, 2.0, 2000.0",
        "750.0, 0.5, 375.0"
    })
    void aeroplaneChargeCalculation(double distanceKm, double weightKg, double expectedCharge) {
        AeroplaneStrategy strategy = new AeroplaneStrategy();
        assertThat(strategy.calculateCharge(distanceKm, weightKg)).isEqualTo(expectedCharge);
    }

    @ParameterizedTest(name = "distance={0}km, weight={1}kg => TRUCK charge Rs {2}")
    @CsvSource({
        "200.0, 1.0, 400.0",
        "100.0, 2.0, 400.0"
    })
    void truckChargeCalculation(double distanceKm, double weightKg, double expectedCharge) {
        TruckStrategy strategy = new TruckStrategy();
        assertThat(strategy.calculateCharge(distanceKm, weightKg)).isEqualTo(expectedCharge);
    }

    @ParameterizedTest(name = "distance={0}km, weight={1}kg => MINI_VAN charge Rs {2}")
    @CsvSource({
        "50.0, 1.0, 150.0",
        "10.0, 2.0, 60.0"
    })
    void miniVanChargeCalculation(double distanceKm, double weightKg, double expectedCharge) {
        MiniVanStrategy strategy = new MiniVanStrategy();
        assertThat(strategy.calculateCharge(distanceKm, weightKg)).isEqualTo(expectedCharge);
    }

    @Test
    void thresholdBoundary_exactlyAt500km_usesAeroplane() {
        TransportStrategy strategy = TransportStrategyFactory.selectStrategy(500.0);
        assertThat(strategy.getModeName()).isEqualTo("AEROPLANE");
    }

    @Test
    void thresholdBoundary_at499km_usesTruck() {
        TransportStrategy strategy = TransportStrategyFactory.selectStrategy(499.0);
        assertThat(strategy.getModeName()).isEqualTo("TRUCK");
    }
}
