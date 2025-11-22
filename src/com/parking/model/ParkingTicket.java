package com.parking.model;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Objects;

/**
 * Represents a parking ticket issued when a vehicle enters
 */
public class ParkingTicket {
    private final String ticketId;
    private final String licensePlate;
    private final String spotId;
    private final VehicleType vehicleType;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double fee;
    private boolean isPaid;
    
    public ParkingTicket(String ticketId, String licensePlate, String spotId, 
                        VehicleType vehicleType, LocalDateTime entryTime) {
        this.ticketId = ticketId;
        this.licensePlate = licensePlate;
        this.spotId = spotId;
        this.vehicleType = vehicleType;
        this.entryTime = entryTime;
        this.exitTime = null;
        this.fee = 0.0;
        this.isPaid = false;
    }
    
    public String getTicketId() {
        return ticketId;
    }
    
    public String getLicensePlate() {
        return licensePlate;
    }
    
    public String getSpotId() {
        return spotId;
    }
    
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    
    public LocalDateTime getExitTime() {
        return exitTime;
    }
    
    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }
    
    public double getFee() {
        return fee;
    }
    
    public void setFee(double fee) {
        this.fee = fee;
    }
    
    public boolean isPaid() {
        return isPaid;
    }
    
    public void markAsPaid() {
        this.isPaid = true;
    }
    
    /**
     * Calculate parking duration in hours
     */
    public long getParkingDurationInHours() {
        if (exitTime == null) {
            return Duration.between(entryTime, LocalDateTime.now()).toHours();
        }
        return Duration.between(entryTime, exitTime).toHours();
    }
    
    /**
     * Calculate parking duration in minutes
     */
    public long getParkingDurationInMinutes() {
        if (exitTime == null) {
            return Duration.between(entryTime, LocalDateTime.now()).toMinutes();
        }
        return Duration.between(entryTime, exitTime).toMinutes();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParkingTicket that = (ParkingTicket) o;
        return Objects.equals(ticketId, that.ticketId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(ticketId);
    }
    
    @Override
    public String toString() {
        return "ParkingTicket{" +
                "ticketId='" + ticketId + '\'' +
                ", licensePlate='" + licensePlate + '\'' +
                ", spotId='" + spotId + '\'' +
                ", vehicleType=" + vehicleType +
                ", entryTime=" + entryTime +
                ", exitTime=" + exitTime +
                ", fee=" + fee +
                ", isPaid=" + isPaid +
                '}';
    }
}
