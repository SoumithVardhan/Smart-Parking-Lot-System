package com.parking.strategy;

import com.parking.model.ParkingSpot;
import com.parking.model.VehicleType;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Strategy to find the nearest available spot (lowest floor, then by section)
 */
public class NearestSpotStrategy implements SpotAllocationStrategy {
    
    @Override
    public Optional<ParkingSpot> findSpot(List<ParkingSpot> availableSpots, VehicleType vehicleType) {
        return availableSpots.stream()
                .filter(spot -> spot.isAvailableFor(vehicleType))
                .min(Comparator.comparingInt(ParkingSpot::getFloor)
                        .thenComparing(ParkingSpot::getSection)
                        .thenComparing(ParkingSpot::getSpotId));
    }
}
