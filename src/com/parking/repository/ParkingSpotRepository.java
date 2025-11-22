package com.parking.repository;

import com.parking.model.ParkingSpot;
import com.parking.model.VehicleType;
import com.parking.model.SpotStatus;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for managing parking spots data
 * Thread-safe implementation using ConcurrentHashMap
 */
public class ParkingSpotRepository {
    private final Map<String, ParkingSpot> spots;
    
    public ParkingSpotRepository() {
        this.spots = new ConcurrentHashMap<>();
    }
    
    /**
     * Add a parking spot
     */
    public void addSpot(ParkingSpot spot) {
        spots.put(spot.getSpotId(), spot);
    }
    
    /**
     * Get spot by ID
     */
    public Optional<ParkingSpot> getSpotById(String spotId) {
        return Optional.ofNullable(spots.get(spotId));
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
     * Get spots by floor
     */
    public List<ParkingSpot> getSpotsByFloor(int floor) {
        return spots.values().stream()
                .filter(spot -> spot.getFloor() == floor)
                .collect(Collectors.toList());
    }
    
    /**
     * Get spots by status
     */
    public List<ParkingSpot> getSpotsByStatus(SpotStatus status) {
        return spots.values().stream()
                .filter(spot -> spot.getStatus() == status)
                .collect(Collectors.toList());
    }
    
    /**
     * Update spot
     */
    public void updateSpot(ParkingSpot spot) {
        spots.put(spot.getSpotId(), spot);
    }
    
    /**
     * Remove spot
     */
    public void removeSpot(String spotId) {
        spots.remove(spotId);
    }
    
    /**
     * Get count of available spots
     */
    public long getAvailableSpotCount() {
        return spots.values().stream()
                .filter(spot -> spot.getStatus() == SpotStatus.AVAILABLE)
                .count();
    }
    
    /**
     * Get count of available spots by type
     */
    public long getAvailableSpotCountByType(VehicleType vehicleType) {
        return spots.values().stream()
                .filter(spot -> spot.isAvailableFor(vehicleType))
                .count();
    }
}
