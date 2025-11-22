package com.parking.model;

/**
 * Enum representing different types of parking spots
 */
public enum SpotType {
    MOTORCYCLE_SPOT(VehicleType.MOTORCYCLE),
    CAR_SPOT(VehicleType.CAR),
    BUS_SPOT(VehicleType.BUS);
    
    private final VehicleType supportedVehicleType;
    
    SpotType(VehicleType supportedVehicleType) {
        this.supportedVehicleType = supportedVehicleType;
    }
    
    public VehicleType getSupportedVehicleType() {
        return supportedVehicleType;
    }
    
    /**
     * Check if this spot type can accommodate the given vehicle type
     */
    public boolean canAccommodate(VehicleType vehicleType) {
        return this.supportedVehicleType.getSize() >= vehicleType.getSize();
    }
}
