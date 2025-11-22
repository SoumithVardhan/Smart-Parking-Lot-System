package com.parking.strategy;

import com.parking.model.ParkingTicket;

/**
 * Flat rate fee calculation strategy
 * Fixed fee based on vehicle type, regardless of duration
 */
public class FlatRateFeeCalculationStrategy implements FeeCalculationStrategy {
    private static final double BASE_FLAT_RATE = 20.0;
    
    @Override
    public double calculateFee(ParkingTicket ticket) {
        // Flat rate multiplied by vehicle type multiplier
        return BASE_FLAT_RATE * ticket.getVehicleType().getRateMultiplier();
    }
}
