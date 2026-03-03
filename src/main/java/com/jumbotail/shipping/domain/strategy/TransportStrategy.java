package com.jumbotail.shipping.domain.strategy;

public interface TransportStrategy {
    double calculateCharge(double distanceKm, double weightKg);
    String getModeName();
    int getEstimatedDays(double distanceKm);
}
