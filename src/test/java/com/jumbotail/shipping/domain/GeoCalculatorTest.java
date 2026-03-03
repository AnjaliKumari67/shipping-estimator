package com.jumbotail.shipping.domain;

import com.jumbotail.shipping.domain.service.GeoCalculator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class GeoCalculatorTest {

    @Test
    void bengaluruToMumbai_shouldBeApproximately845km() {
        double distance = GeoCalculator.haversineDistance(12.9716, 77.5946, 19.0760, 72.8777);
        assertThat(distance).isCloseTo(845.0, within(30.0));
    }

    @Test
    void delhiToMumbai_shouldBeApproximately1140km() {
        double distance = GeoCalculator.haversineDistance(28.6139, 77.2090, 19.0760, 72.8777);
        assertThat(distance).isCloseTo(1140.0, within(50.0));
    }

    @Test
    void sameLocation_shouldBeZero() {
        double distance = GeoCalculator.haversineDistance(12.9716, 77.5946, 12.9716, 77.5946);
        assertThat(distance).isCloseTo(0.0, within(0.01));
    }

    @Test
    void shortLocalDistance_shouldBeLessThan100km() {
        // Bengaluru to Hosur (~40 km)
        double distance = GeoCalculator.haversineDistance(12.9716, 77.5946, 12.7409, 77.8253);
        assertThat(distance).isLessThan(100.0);
    }
}
