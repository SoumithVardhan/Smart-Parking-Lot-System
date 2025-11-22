package com.parking.repository;

import com.parking.model.ParkingFloor;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repository for managing parking floors
 * Thread-safe implementation using ConcurrentHashMap
 */
public class ParkingFloorRepository {
    private final Map<Integer, ParkingFloor> floors;
    
    public ParkingFloorRepository() {
        this.floors = new ConcurrentHashMap<>();
    }
    
    /**
     * Add a floor
     */
    public void addFloor(ParkingFloor floor) {
        floors.put(floor.getFloorNumber(), floor);
    }
    
    /**
     * Get floor by number
     */
    public Optional<ParkingFloor> getFloorByNumber(int floorNumber) {
        return Optional.ofNullable(floors.get(floorNumber));
    }
    
    /**
     * Get all floors
     */
    public List<ParkingFloor> getAllFloors() {
        return new ArrayList<>(floors.values());
    }
    
    /**
     * Remove floor
     */
    public void removeFloor(int floorNumber) {
        floors.remove(floorNumber);
    }
    
    /**
     * Get floor count
     */
    public int getFloorCount() {
        return floors.size();
    }
}
