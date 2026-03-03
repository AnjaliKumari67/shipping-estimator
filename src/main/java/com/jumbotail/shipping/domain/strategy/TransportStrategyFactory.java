package com.jumbotail.shipping.domain.strategy;

public class TransportStrategyFactory {

    private static final double AEROPLANE_THRESHOLD_KM = 500.0;
    private static final double TRUCK_THRESHOLD_KM = 100.0;

    private static final AeroplaneStrategy AEROPLANE = new AeroplaneStrategy();
    private static final TruckStrategy TRUCK = new TruckStrategy();
    private static final MiniVanStrategy MINI_VAN = new MiniVanStrategy();

    private TransportStrategyFactory() {}

    public static TransportStrategy selectStrategy(double distanceKm) {
        if (distanceKm >= AEROPLANE_THRESHOLD_KM) return AEROPLANE;
        if (distanceKm >= TRUCK_THRESHOLD_KM) return TRUCK;
        return MINI_VAN;
    }
}
