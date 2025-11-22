package com.parking.service;

import com.parking.model.*;
import com.parking.repository.ParkingTicketRepository;
import com.parking.observer.Observer;
import com.parking.observer.Subject;
import com.parking.strategy.FeeCalculationStrategy;
import com.parking.strategy.HourlyFeeCalculationStrategy;
import com.parking.util.IdGenerator;
import com.parking.util.Logger;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Main service for parking operations (check-in/check-out)
 * Implements Subject for Observer pattern
 */
public class ParkingService implements Subject {
    private final ParkingSpotService spotService;
    private final VehicleService vehicleService;
    private final ParkingTicketRepository ticketRepository;
    private final IdGenerator idGenerator;
    private final Logger logger;
    private FeeCalculationStrategy feeCalculationStrategy;
    private final List<Observer> observers;
    private final ReentrantLock lock;
    
    public ParkingService(ParkingSpotService spotService, 
                         VehicleService vehicleService,
                         ParkingTicketRepository ticketRepository) {
        this.spotService = spotService;
        this.vehicleService = vehicleService;
        this.ticketRepository = ticketRepository;
        this.idGenerator = IdGenerator.getInstance();
        this.logger = Logger.getInstance();
        this.feeCalculationStrategy = new HourlyFeeCalculationStrategy(); // Default
        this.observers = new ArrayList<>();
        this.lock = new ReentrantLock();
    }
    
    /**
     * Set fee calculation strategy
     */
    public void setFeeCalculationStrategy(FeeCalculationStrategy strategy) {
        this.feeCalculationStrategy = strategy;
        logger.info("Fee calculation strategy changed to: " + strategy.getClass().getSimpleName());
    }
    
    @Override
    public void attach(Observer observer) {
        observers.add(observer);
        logger.info("Observer attached: " + observer.getClass().getSimpleName());
    }
    
    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
        logger.info("Observer detached: " + observer.getClass().getSimpleName());
    }
    
    @Override
    public void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message);
        }
    }
    
    /**
     * Check-in a vehicle (entry)
     * Thread-safe implementation for concurrent vehicle entries
     */
    public ParkingTicket checkIn(Vehicle vehicle) {
        lock.lock();
        try {
            logger.info("Processing check-in for vehicle: " + vehicle.getLicensePlate());
            
            // Check if vehicle already has an active ticket
            Optional<ParkingTicket> existingTicket = 
                ticketRepository.getActiveTicketByLicensePlate(vehicle.getLicensePlate());
            
            if (existingTicket.isPresent()) {
                String message = "Vehicle " + vehicle.getLicensePlate() + 
                               " already has an active parking session";
                logger.warn(message);
                throw new IllegalStateException(message);
            }
            
            // Find available spot
            Optional<ParkingSpot> availableSpot = spotService.findAvailableSpot(vehicle.getType());
            
            if (!availableSpot.isPresent()) {
                String message = "No available parking spot for vehicle type: " + vehicle.getType();
                logger.warn(message);
                notifyObservers("Parking lot full for " + vehicle.getType() + " vehicles!");
                throw new IllegalStateException(message);
            }
            
            ParkingSpot spot = availableSpot.get();
            
            // Park vehicle in spot
            spot.parkVehicle(vehicle);
            spotService.updateSpotStatus(spot.getSpotId(), SpotStatus.OCCUPIED);
            
            // Register vehicle if not already registered
            if (!vehicleService.vehicleExists(vehicle.getLicensePlate())) {
                vehicleService.registerVehicle(vehicle);
            }
            
            // Create parking ticket
            String ticketId = idGenerator.generateTicketId();
            ParkingTicket ticket = new ParkingTicket(
                ticketId,
                vehicle.getLicensePlate(),
                spot.getSpotId(),
                vehicle.getType(),
                LocalDateTime.now()
            );
            
            ticketRepository.saveTicket(ticket);
            
            String message = String.format(
                "Vehicle %s checked in at spot %s. Ticket: %s",
                vehicle.getLicensePlate(), spot.getSpotId(), ticketId
            );
            
            logger.info(message);
            notifyObservers(message);
            
            return ticket;
            
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Check-out a vehicle (exit)
     * Thread-safe implementation for concurrent vehicle exits
     */
    public double checkOut(String ticketId) {
        lock.lock();
        try {
            logger.info("Processing check-out for ticket: " + ticketId);
            
            // Get ticket
            Optional<ParkingTicket> ticketOpt = ticketRepository.getTicketById(ticketId);
            
            if (!ticketOpt.isPresent()) {
                String message = "Ticket not found: " + ticketId;
                logger.error(message);
                throw new IllegalArgumentException(message);
            }
            
            ParkingTicket ticket = ticketOpt.get();
            
            if (ticket.getExitTime() != null) {
                String message = "Vehicle already checked out";
                logger.warn(message);
                throw new IllegalStateException(message);
            }
            
            // Set exit time
            ticket.setExitTime(LocalDateTime.now());
            
            // Calculate fee
            double fee = feeCalculationStrategy.calculateFee(ticket);
            ticket.setFee(fee);
            ticket.markAsPaid();
            
            // Update ticket
            ticketRepository.updateTicket(ticket);
            ticketRepository.removeActiveTicketMapping(ticket.getLicensePlate());
            
            // Free up the parking spot
            Optional<ParkingSpot> spotOpt = spotService.getSpotById(ticket.getSpotId());
            if (spotOpt.isPresent()) {
                ParkingSpot spot = spotOpt.get();
                spot.removeVehicle();
                spotService.updateSpotStatus(spot.getSpotId(), SpotStatus.AVAILABLE);
            }
            
            String message = String.format(
                "Vehicle %s checked out. Duration: %d hours. Fee: $%.2f",
                ticket.getLicensePlate(), 
                ticket.getParkingDurationInHours(),
                fee
            );
            
            logger.info(message);
            notifyObservers(message);
            
            return fee;
            
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Get ticket by ID
     */
    public Optional<ParkingTicket> getTicket(String ticketId) {
        return ticketRepository.getTicketById(ticketId);
    }
    
    /**
     * Get active ticket for a vehicle
     */
    public Optional<ParkingTicket> getActiveTicketForVehicle(String licensePlate) {
        return ticketRepository.getActiveTicketByLicensePlate(licensePlate);
    }
    
    /**
     * Get all active tickets
     */
    public List<ParkingTicket> getActiveTickets() {
        return ticketRepository.getActiveTickets();
    }
    
    /**
     * Get parking summary
     */
    public String getParkingSummary() {
        List<ParkingTicket> activeTickets = getActiveTickets();
        StringBuilder summary = new StringBuilder();
        
        summary.append("\n=== Parking Summary ===\n");
        summary.append("Active vehicles: ").append(activeTickets.size()).append("\n");
        summary.append(spotService.getAvailabilitySummary());
        
        return summary.toString();
    }
}
