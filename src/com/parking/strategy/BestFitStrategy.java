package com.parking.strategy;

import com.parking.model.ParkingSpot;
import com.parking.model.VehicleType;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Strategy to find the best fit spot (smallest spot that can accommodate the vehicle)
 * This maximizes space utilization by avoiding using large spots for small vehicles
 */
public class BestFitStrategy implements SpotAllocationStrategy {
    
    @Override
    public Optional<ParkingSpot> findSpot(List<ParkingSpot> availableSpots, VehicleType vehicleType) {
        return availableSpots.stream()
                .filter(spot -> spot.isAvailableFor(vehicleType))
                // Prefer spots that exactly match the vehicle type
                .min(Comparator.comparing((ParkingSpot spot) -> 
                        spot.getSpotType().getSupportedVehicleType().getSize())
                        .thenComparingInt(ParkingSpot::getFloor)
                        .thenComparing(ParkingSpot::getSection));
    }
}
