package com.parking.model;

/**
 * Enum representing different types of vehicles
 */
public enum VehicleType {
    MOTORCYCLE(1, 1.0),    // Small size, lower rate
    CAR(2, 2.0),           // Medium size, standard rate
    BUS(3, 4.0);           // Large size, higher rate
    
    private final int size;
    private final double rateMultiplier;
    
    VehicleType(int size, double rateMultiplier) {
        this.size = size;
        this.rateMultiplier = rateMultiplier;
    }
    
    public int getSize() {
        return size;
    }
    
    public double getRateMultiplier() {
        return rateMultiplier;
    }
}
