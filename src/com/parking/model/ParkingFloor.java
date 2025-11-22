package com.parking.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

/**
 * Represents a floor in the parking lot
 */
public class ParkingFloor {
    private final int floorNumber;
    private final Map<String, ParkingSpot> spots;
    private final Map<VehicleType, Integer> availableSpotsByType;
    
    public ParkingFloor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.spots = new HashMap<>();
        this.availableSpotsByType = new HashMap<>();
        
        // Initialize counters
        for (VehicleType type : VehicleType.values()) {
            availableSpotsByType.put(type, 0);
        }
    }
    
    public int getFloorNumber() {
        return floorNumber;
    }
    
    /**
     * Add a parking spot to this floor
     */
    public void addSpot(ParkingSpot spot) {
        if (spot.getFloor() != this.floorNumber) {
            throw new IllegalArgumentException("Spot floor does not match this floor");
        }
        spots.put(spot.getSpotId(), spot);
        if (spot.getStatus() == SpotStatus.AVAILABLE) {
            VehicleType supportedType = spot.getSpotType().getSupportedVehicleType();
            availableSpotsByType.put(supportedType, 
                availableSpotsByType.get(supportedType) + 1);
        }
    }
    
    /**
     * Get spot by ID
     */
    public ParkingSpot getSpot(String spotId) {
        return spots.get(spotId);
    }
    
    /**
     * Get all spots
     */
    public List<ParkingSpot> getAllSpots() {
        return new ArrayList<>(spots.values());
    }
    
    /**
     * Get available spots for a vehicle type
     */
    public List<ParkingSpot> getAvailableSpotsForType(VehicleType vehicleType) {
        return spots.values().stream()
                .filter(spot -> spot.isAvailableFor(vehicleType))
                .collect(Collectors.toList());
    }
    
    /**
     * Get count of available spots for a vehicle type
     */
    public int getAvailableSpotCount(VehicleType vehicleType) {
        return availableSpotsByType.getOrDefault(vehicleType, 0);
    }
    
    /**
     * Update available spot count when spot status changes
     */
    public void updateAvailableSpotCount(ParkingSpot spot, SpotStatus oldStatus, SpotStatus newStatus) {
        VehicleType supportedType = spot.getSpotType().getSupportedVehicleType();
        int currentCount = availableSpotsByType.get(supportedType);
        
        if (oldStatus == SpotStatus.AVAILABLE && newStatus != SpotStatus.AVAILABLE) {
            availableSpotsByType.put(supportedType, currentCount - 1);
        } else if (oldStatus != SpotStatus.AVAILABLE && newStatus == SpotStatus.AVAILABLE) {
            availableSpotsByType.put(supportedType, currentCount + 1);
        }
    }
    
    /**
     * Check if floor has available spots for vehicle type
     */
    public boolean hasAvailableSpot(VehicleType vehicleType) {
        return getAvailableSpotCount(vehicleType) > 0;
    }
    
    @Override
    public String toString() {
        return "ParkingFloor{" +
                "floorNumber=" + floorNumber +
                ", totalSpots=" + spots.size() +
                ", availableSpots=" + availableSpotsByType +
                '}';
    }
}
