package com.jumbotail.shipping.domain.strategy;

public class MiniVanStrategy implements TransportStrategy {

    private static final double RATE_PER_KM_PER_KG = 3.0;

    @Override
    public double calculateCharge(double distanceKm, double weightKg) {
        return distanceKm * weightKg * RATE_PER_KM_PER_KG;
    }

    @Override
    public String getModeName() {
        return "MINI_VAN";
    }

    @Override
    public int getEstimatedDays(double distanceKm) {
        return 1;
    }
}
