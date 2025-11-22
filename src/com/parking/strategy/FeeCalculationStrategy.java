package com.parking.strategy;

import com.parking.model.ParkingTicket;

/**
 * Strategy interface for different fee calculation methods
 */
public interface FeeCalculationStrategy {
    /**
     * Calculate parking fee based on the ticket
     * 
     * @param ticket Parking ticket containing entry/exit times and vehicle type
     * @return Calculated fee
     */
    double calculateFee(ParkingTicket ticket);
}
