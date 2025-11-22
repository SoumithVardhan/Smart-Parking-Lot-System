package com.parking.service;

import com.parking.model.*;
import com.parking.repository.ParkingSpotRepository;
import com.parking.repository.ParkingFloorRepository;
import com.parking.strategy.SpotAllocationStrategy;
import com.parking.strategy.NearestSpotStrategy;
import com.parking.util.Logger;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing parking spots
 */
public class ParkingSpotService {
    private final ParkingSpotRepository spotRepository;
    private final ParkingFloorRepository floorRepository;
    private SpotAllocationStrategy allocationStrategy;
    private final Logger logger;
    
    public ParkingSpotService(ParkingSpotRepository spotRepository, 
                             ParkingFloorRepository floorRepository) {
        this.spotRepository = spotRepository;
        this.floorRepository = floorRepository;
        this.allocationStrategy = new NearestSpotStrategy(); // Default strategy
        this.logger = Logger.getInstance();
    }
    
    /**
     * Set spot allocation strategy
     */
    public void setAllocationStrategy(SpotAllocationStrategy strategy) {
        this.allocationStrategy = strategy;
        logger.info("Spot allocation strategy changed to: " + strategy.getClass().getSimpleName());
    }
    
    /**
     * Add a parking spot
     */
    public void addSpot(ParkingSpot spot) {
        spotRepository.addSpot(spot);
        
        // Also add to floor
        Optional<ParkingFloor> floor = floorRepository.getFloorByNumber(spot.getFloor());
        if (floor.isPresent()) {
            floor.get().addSpot(spot);
        } else {
            // Create floor if it doesn't exist
            ParkingFloor newFloor = new ParkingFloor(spot.getFloor());
            newFloor.addSpot(spot);
            floorRepository.addFloor(newFloor);
        }
        
        logger.info("Added parking spot: " + spot.getSpotId());
    }
    
    /**
     * Find an available spot for a vehicle type using the current strategy
     */
    public Optional<ParkingSpot> findAvailableSpot(VehicleType vehicleType) {
        List<ParkingSpot> availableSpots = spotRepository.getAvailableSpotsForType(vehicleType);
        return allocationStrategy.findSpot(availableSpots, vehicleType);
    }
    
    /**
     * Get spot by ID
     */
    public Optional<ParkingSpot> getSpotById(String spotId) {
        return spotRepository.getSpotById(spotId);
    }
    
    /**
     * Update spot status
     */
    public void updateSpotStatus(String spotId, SpotStatus newStatus) {
        Optional<ParkingSpot> spotOpt = spotRepository.getSpotById(spotId);
        if (spotOpt.isPresent()) {
            ParkingSpot spot = spotOpt.get();
            SpotStatus oldStatus = spot.getStatus();
            spot.setStatus(newStatus);
            spotRepository.updateSpot(spot);
            
            // Update floor availability count
            Optional<ParkingFloor> floor = floorRepository.getFloorByNumber(spot.getFloor());
            floor.ifPresent(f -> f.updateAvailableSpotCount(spot, oldStatus, newStatus));
            
            logger.info("Updated spot " + spotId + " status from " + oldStatus + " to " + newStatus);
        }
    }
    
    /**
     * Get available spot count
     */
    public long getAvailableSpotCount() {
        return spotRepository.getAvailableSpotCount();
    }
    
    /**
     * Get available spot count by vehicle type
     */
    public long getAvailableSpotCountByType(VehicleType vehicleType) {
        return spotRepository.getAvailableSpotCountByType(vehicleType);
    }
    
    /**
     * Get all spots
     */
    public List<ParkingSpot> getAllSpots() {
        return spotRepository.getAllSpots();
    }
    
    /**
     * Get spots by floor
     */
    public List<ParkingSpot> getSpotsByFloor(int floor) {
        return spotRepository.getSpotsByFloor(floor);
    }
    
    /**
     * Get availability summary
     */
    public String getAvailabilitySummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("\n=== Parking Availability Summary ===\n");
        
        for (VehicleType type : VehicleType.values()) {
            long available = getAvailableSpotCountByType(type);
            summary.append(String.format("%s spots: %d available\n", type, available));
        }
        
        summary.append("Total available spots: ").append(getAvailableSpotCount()).append("\n");
        return summary.toString();
    }
}
