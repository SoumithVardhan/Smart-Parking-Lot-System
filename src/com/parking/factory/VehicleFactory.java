package com.parking.factory;

import com.parking.model.Vehicle;
import com.parking.model.VehicleType;

/**
 * Factory class for creating different types of vehicles
 */
public class VehicleFactory {
    
    /**
     * Create a motorcycle
     */
    public static Vehicle createMotorcycle(String licensePlate, String ownerName, String ownerPhone) {
        return new Vehicle(licensePlate, VehicleType.MOTORCYCLE, ownerName, ownerPhone);
    }
    
    /**
     * Create a car
     */
    public static Vehicle createCar(String licensePlate, String ownerName, String ownerPhone) {
        return new Vehicle(licensePlate, VehicleType.CAR, ownerName, ownerPhone);
    }
    
    /**
     * Create a bus
     */
    public static Vehicle createBus(String licensePlate, String ownerName, String ownerPhone) {
        return new Vehicle(licensePlate, VehicleType.BUS, ownerName, ownerPhone);
    }
    
    /**
     * Create a vehicle of specified type
     */
    public static Vehicle createVehicle(String licensePlate, VehicleType type, 
                                       String ownerName, String ownerPhone) {
        return new Vehicle(licensePlate, type, ownerName, ownerPhone);
    }
}
