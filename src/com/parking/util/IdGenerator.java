package com.parking.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Singleton utility class for generating unique IDs
 */
public class IdGenerator {
    private static IdGenerator instance;
    private final AtomicLong ticketCounter;
    private final AtomicLong spotCounter;
    
    private IdGenerator() {
        this.ticketCounter = new AtomicLong(1000);
        this.spotCounter = new AtomicLong(1);
    }
    
    /**
     * Get singleton instance
     */
    public static synchronized IdGenerator getInstance() {
        if (instance == null) {
            instance = new IdGenerator();
        }
        return instance;
    }
    
    /**
     * Generate unique ticket ID
     */
    public String generateTicketId() {
        return "TKT-" + ticketCounter.getAndIncrement();
    }
    
    /**
     * Generate unique spot ID
     */
    public String generateSpotId(int floor, String section, int spotNumber) {
        return "SPOT-F" + floor + "-" + section + "-" + String.format("%03d", spotNumber);
    }
}
