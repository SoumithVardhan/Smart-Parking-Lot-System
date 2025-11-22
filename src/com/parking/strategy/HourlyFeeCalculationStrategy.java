package com.parking.strategy;

import com.parking.model.ParkingTicket;

/**
 * Hourly fee calculation strategy
 * Base rate per hour * vehicle type multiplier
 */
public class HourlyFeeCalculationStrategy implements FeeCalculationStrategy {
    private static final double BASE_RATE_PER_HOUR = 10.0;
    private static final double MINIMUM_FEE = 5.0;
    
    @Override
    public double calculateFee(ParkingTicket ticket) {
        long hours = ticket.getParkingDurationInHours();
        
        // If parked for less than an hour, charge minimum fee
        if (hours == 0) {
            return MINIMUM_FEE;
        }
        
        // Calculate fee: hours * base rate * vehicle type multiplier
        double fee = hours * BASE_RATE_PER_HOUR * ticket.getVehicleType().getRateMultiplier();
        
        return Math.max(fee, MINIMUM_FEE);
    }
}
