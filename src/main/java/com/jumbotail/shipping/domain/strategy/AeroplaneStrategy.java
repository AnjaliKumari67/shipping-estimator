package com.jumbotail.shipping.domain.strategy;

public class AeroplaneStrategy implements TransportStrategy {

    private static final double RATE_PER_KM_PER_KG = 1.0;

    @Override
    public double calculateCharge(double distanceKm, double weightKg) {
        return distanceKm * weightKg * RATE_PER_KM_PER_KG;
    }

    @Override
    public String getModeName() {
        return "AEROPLANE";
    }

    @Override
    public int getEstimatedDays(double distanceKm) {
        return 1;
    }
}
