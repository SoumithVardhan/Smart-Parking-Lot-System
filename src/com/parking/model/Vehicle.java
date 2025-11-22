package com.parking.model;

import java.util.Objects;

/**
 * Represents a vehicle in the parking lot system
 */
public class Vehicle {
    private final String licensePlate;
    private final VehicleType type;
    private final String ownerName;
    private final String ownerPhone;
    
    public Vehicle(String licensePlate, VehicleType type, String ownerName, String ownerPhone) {
        this.licensePlate = licensePlate;
        this.type = type;
        this.ownerName = ownerName;
        this.ownerPhone = ownerPhone;
    }
    
    public String getLicensePlate() {
        return licensePlate;
    }
    
    public VehicleType getType() {
        return type;
    }
    
    public String getOwnerName() {
        return ownerName;
    }
    
    public String getOwnerPhone() {
        return ownerPhone;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle vehicle = (Vehicle) o;
        return Objects.equals(licensePlate, vehicle.licensePlate);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(licensePlate);
    }
    
    @Override
    public String toString() {
        return "Vehicle{" +
                "licensePlate='" + licensePlate + '\'' +
                ", type=" + type +
                ", ownerName='" + ownerName + '\'' +
                '}';
    }
}
