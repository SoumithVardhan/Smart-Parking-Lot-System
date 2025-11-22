package com.parking.repository;

import com.parking.model.Vehicle;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repository for managing vehicle data
 * Thread-safe implementation using ConcurrentHashMap
 */
public class VehicleRepository {
    private final Map<String, Vehicle> vehicles;
    
    public VehicleRepository() {
        this.vehicles = new ConcurrentHashMap<>();
    }
    
    /**
     * Add or update a vehicle
     */
    public void saveVehicle(Vehicle vehicle) {
        vehicles.put(vehicle.getLicensePlate(), vehicle);
    }
    
    /**
     * Get vehicle by license plate
     */
    public Optional<Vehicle> getVehicleByLicensePlate(String licensePlate) {
        return Optional.ofNullable(vehicles.get(licensePlate));
    }
    
    /**
     * Get all vehicles
     */
    public List<Vehicle> getAllVehicles() {
        return new ArrayList<>(vehicles.values());
    }
    
    /**
     * Remove vehicle
     */
    public void removeVehicle(String licensePlate) {
        vehicles.remove(licensePlate);
    }
    
    /**
     * Check if vehicle exists
     */
    public boolean vehicleExists(String licensePlate) {
        return vehicles.containsKey(licensePlate);
    }
}
