package com.parking.model;

import java.util.Objects;

/**
 * Represents a parking spot in the parking lot
 */
public class ParkingSpot {
    private final String spotId;
    private final int floor;
    private final String section;
    private final SpotType spotType;
    private SpotStatus status;
    private Vehicle parkedVehicle;
    
    public ParkingSpot(String spotId, int floor, String section, SpotType spotType) {
        this.spotId = spotId;
        this.floor = floor;
        this.section = section;
        this.spotType = spotType;
        this.status = SpotStatus.AVAILABLE;
        this.parkedVehicle = null;
    }
    
    public String getSpotId() {
        return spotId;
    }
    
    public int getFloor() {
        return floor;
    }
    
    public String getSection() {
        return section;
    }
    
    public SpotType getSpotType() {
        return spotType;
    }
    
    public SpotStatus getStatus() {
        return status;
    }
    
    public void setStatus(SpotStatus status) {
        this.status = status;
    }
    
    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }
    
    public void setParkedVehicle(Vehicle vehicle) {
        this.parkedVehicle = vehicle;
    }
    
    /**
     * Check if this spot is available and can accommodate the given vehicle type
     */
    public boolean isAvailableFor(VehicleType vehicleType) {
        return status == SpotStatus.AVAILABLE && spotType.canAccommodate(vehicleType);
    }
    
    /**
     * Park a vehicle in this spot
     */
    public void parkVehicle(Vehicle vehicle) {
        if (status != SpotStatus.AVAILABLE) {
            throw new IllegalStateException("Spot is not available");
        }
        if (!spotType.canAccommodate(vehicle.getType())) {
            throw new IllegalArgumentException("Spot cannot accommodate this vehicle type");
        }
        this.parkedVehicle = vehicle;
        this.status = SpotStatus.OCCUPIED;
    }
    
    /**
     * Remove vehicle from this spot
     */
    public Vehicle removeVehicle() {
        if (status != SpotStatus.OCCUPIED) {
            throw new IllegalStateException("No vehicle parked in this spot");
        }
        Vehicle vehicle = this.parkedVehicle;
        this.parkedVehicle = null;
        this.status = SpotStatus.AVAILABLE;
        return vehicle;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParkingSpot that = (ParkingSpot) o;
        return Objects.equals(spotId, that.spotId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(spotId);
    }
    
    @Override
    public String toString() {
        return "ParkingSpot{" +
                "spotId='" + spotId + '\'' +
                ", floor=" + floor +
                ", section='" + section + '\'' +
                ", spotType=" + spotType +
                ", status=" + status +
                '}';
    }
}
