package com.parking.strategy;

import com.parking.model.ParkingSpot;
import com.parking.model.VehicleType;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Strategy to randomly allocate an available spot
 * Useful for load balancing across floors
 */
public class RandomSpotStrategy implements SpotAllocationStrategy {
    private final Random random;
    
    public RandomSpotStrategy() {
        this.random = new Random();
    }
    
    @Override
    public Optional<ParkingSpot> findSpot(List<ParkingSpot> availableSpots, VehicleType vehicleType) {
        List<ParkingSpot> suitableSpots = availableSpots.stream()
                .filter(spot -> spot.isAvailableFor(vehicleType))
                .collect(Collectors.toList());
        
        if (suitableSpots.isEmpty()) {
            return Optional.empty();
        }
        
        return Optional.of(suitableSpots.get(random.nextInt(suitableSpots.size())));
    }
}
