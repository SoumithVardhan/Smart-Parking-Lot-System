package com.parking.service;

import com.parking.model.Vehicle;
import com.parking.repository.VehicleRepository;
import com.parking.util.Logger;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing vehicles
 */
public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final Logger logger;
    
    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
        this.logger = Logger.getInstance();
    }
    
    /**
     * Register a vehicle
     */
    public void registerVehicle(Vehicle vehicle) {
        vehicleRepository.saveVehicle(vehicle);
        logger.info("Registered vehicle: " + vehicle.getLicensePlate());
    }
    
    /**
     * Get vehicle by license plate
     */
    public Optional<Vehicle> getVehicleByLicensePlate(String licensePlate) {
        return vehicleRepository.getVehicleByLicensePlate(licensePlate);
    }
    
    /**
     * Get all vehicles
     */
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.getAllVehicles();
    }
    
    /**
     * Check if vehicle exists
     */
    public boolean vehicleExists(String licensePlate) {
        return vehicleRepository.vehicleExists(licensePlate);
    }
    
    /**
     * Remove vehicle
     */
    public void removeVehicle(String licensePlate) {
        vehicleRepository.removeVehicle(licensePlate);
        logger.info("Removed vehicle: " + licensePlate);
    }
}
