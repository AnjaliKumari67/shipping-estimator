package com.jumbotail.shipping.domain.strategy;

public class TruckStrategy implements TransportStrategy {

    private static final double RATE_PER_KM_PER_KG = 2.0;

    @Override
    public double calculateCharge(double distanceKm, double weightKg) {
        return distanceKm * weightKg * RATE_PER_KM_PER_KG;
    }

    @Override
    public String getModeName() {
        return "TRUCK";
    }

    @Override
    public int getEstimatedDays(double distanceKm) {
        return distanceKm >= 300 ? 2 : 1;
    }
}
