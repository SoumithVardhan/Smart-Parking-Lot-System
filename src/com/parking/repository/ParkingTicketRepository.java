package com.parking.repository;

import com.parking.model.ParkingTicket;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for managing parking tickets
 * Thread-safe implementation using ConcurrentHashMap
 */
public class ParkingTicketRepository {
    private final Map<String, ParkingTicket> tickets;
    private final Map<String, String> licensePlateToTicketId;
    
    public ParkingTicketRepository() {
        this.tickets = new ConcurrentHashMap<>();
        this.licensePlateToTicketId = new ConcurrentHashMap<>();
    }
    
    /**
     * Save a parking ticket
     */
    public void saveTicket(ParkingTicket ticket) {
        tickets.put(ticket.getTicketId(), ticket);
        licensePlateToTicketId.put(ticket.getLicensePlate(), ticket.getTicketId());
    }
    
    /**
     * Get ticket by ID
     */
    public Optional<ParkingTicket> getTicketById(String ticketId) {
        return Optional.ofNullable(tickets.get(ticketId));
    }
    
    /**
     * Get active ticket by license plate
     */
    public Optional<ParkingTicket> getActiveTicketByLicensePlate(String licensePlate) {
        String ticketId = licensePlateToTicketId.get(licensePlate);
        if (ticketId != null) {
            ParkingTicket ticket = tickets.get(ticketId);
            if (ticket != null && ticket.getExitTime() == null) {
                return Optional.of(ticket);
            }
        }
        return Optional.empty();
    }
    
    /**
     * Get all tickets
     */
    public List<ParkingTicket> getAllTickets() {
        return new ArrayList<>(tickets.values());
    }
    
    /**
     * Get active tickets (not checked out)
     */
    public List<ParkingTicket> getActiveTickets() {
        return tickets.values().stream()
                .filter(ticket -> ticket.getExitTime() == null)
                .collect(Collectors.toList());
    }
    
    /**
     * Update ticket
     */
    public void updateTicket(ParkingTicket ticket) {
        tickets.put(ticket.getTicketId(), ticket);
    }
    
    /**
     * Remove active ticket mapping when vehicle exits
     */
    public void removeActiveTicketMapping(String licensePlate) {
        licensePlateToTicketId.remove(licensePlate);
    }
    
    /**
     * Get unpaid tickets
     */
    public List<ParkingTicket> getUnpaidTickets() {
        return tickets.values().stream()
                .filter(ticket -> !ticket.isPaid())
                .collect(Collectors.toList());
    }
}
