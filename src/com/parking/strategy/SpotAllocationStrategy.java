package com.parking.strategy;

import com.parking.model.ParkingSpot;
import com.parking.model.VehicleType;

import java.util.List;
import java.util.Optional;

/**
 * Strategy interface for different parking spot allocation algorithms
 */
public interface SpotAllocationStrategy {
    /**
     * Find the best available spot for the given vehicle type
     * 
     * @param availableSpots List of available spots
     * @param vehicleType Type of vehicle to park
     * @return Optional containing the best spot, or empty if no suitable spot found
     */
    Optional<ParkingSpot> findSpot(List<ParkingSpot> availableSpots, VehicleType vehicleType);
}
