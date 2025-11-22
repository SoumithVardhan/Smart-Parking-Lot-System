package com.parking;

import com.parking.factory.VehicleFactory;
import com.parking.model.*;
import com.parking.observer.*;
import com.parking.repository.*;
import com.parking.service.*;
import com.parking.strategy.*;
import com.parking.util.IdGenerator;
import com.parking.util.Logger;

/**
 * Main class demonstrating the Smart Parking Lot System
 * 
 * This system implements:
 * - Automatic parking spot allocation based on vehicle size
 * - Check-in and check-out with time tracking
 * - Dynamic fee calculation based on duration and vehicle type
 * - Real-time availability updates
 * - Observer pattern for notifications
 * - Strategy pattern for spot allocation and fee calculation
 * - Factory pattern for vehicle creation
 * - Thread-safe operations for concurrent access
 */
public class SmartParkingLotSystem {
    
    public static void main(String[] args) {
        Logger logger = Logger.getInstance();
        logger.info("=== Smart Parking Lot System Started ===");
        
        // Initialize repositories
        ParkingSpotRepository spotRepository = new ParkingSpotRepository();
        VehicleRepository vehicleRepository = new VehicleRepository();
        ParkingTicketRepository ticketRepository = new ParkingTicketRepository();
        ParkingFloorRepository floorRepository = new ParkingFloorRepository();
        
        // Initialize services
        ParkingSpotService spotService = new ParkingSpotService(spotRepository, floorRepository);
        VehicleService vehicleService = new VehicleService(vehicleRepository);
        ParkingService parkingService = new ParkingService(spotService, vehicleService, ticketRepository);
        
        // Setup notification observers
        parkingService.attach(new EmailNotificationObserver("admin@parking.com"));
        parkingService.attach(new SMSNotificationObserver("+1-555-0100"));
        parkingService.attach(new DisplayNotificationObserver("Main-Display"));
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("SMART PARKING LOT SYSTEM - DEMONSTRATION");
        System.out.println("=".repeat(60));
        
        // ===== DEMO 1: Initialize Parking Lot =====
        System.out.println("\n📋 DEMO 1: Initializing Parking Lot Structure");
        System.out.println("-".repeat(60));
        initializeParkingLot(spotService);
        System.out.println(spotService.getAvailabilitySummary());
        
        // ===== DEMO 2: Vehicle Check-In with Different Strategies =====
        System.out.println("\n🚗 DEMO 2: Vehicle Check-In Operations");
        System.out.println("-".repeat(60));
        
        // Create vehicles using Factory pattern
        Vehicle car1 = VehicleFactory.createCar("ABC-123", "John Doe", "555-0101");
        Vehicle car2 = VehicleFactory.createCar("XYZ-789", "Jane Smith", "555-0102");
        Vehicle motorcycle1 = VehicleFactory.createMotorcycle("MTR-456", "Bob Wilson", "555-0103");
        Vehicle bus1 = VehicleFactory.createBus("BUS-001", "Transit Co", "555-0104");
        
        // Check in vehicles with default strategy (Nearest Spot)
        System.out.println("\n✅ Using Nearest Spot Strategy:");
        ParkingTicket ticket1 = parkingService.checkIn(car1);
        displayTicketInfo(ticket1);
        
        ParkingTicket ticket2 = parkingService.checkIn(motorcycle1);
        displayTicketInfo(ticket2);
        
        // Change to Best Fit Strategy
        System.out.println("\n✅ Switching to Best Fit Strategy:");
        spotService.setAllocationStrategy(new BestFitStrategy());
        ParkingTicket ticket3 = parkingService.checkIn(car2);
        displayTicketInfo(ticket3);
        
        ParkingTicket ticket4 = parkingService.checkIn(bus1);
        displayTicketInfo(ticket4);
        
        // Show current status
        System.out.println(parkingService.getParkingSummary());
        
        // ===== DEMO 3: Simulate Time Passage and Check-Out =====
        System.out.println("\n💰 DEMO 3: Vehicle Check-Out and Fee Calculation");
        System.out.println("-".repeat(60));
        
        // Simulate parking for different durations (in real system, time would pass naturally)
        System.out.println("\n💳 Check-out with Hourly Fee Strategy:");
        double fee1 = parkingService.checkOut(ticket1.getTicketId());
        System.out.println(String.format("💵 Total Fee: $%.2f", fee1));
        
        // Change to Flat Rate Strategy
        System.out.println("\n💳 Switching to Flat Rate Fee Strategy:");
        parkingService.setFeeCalculationStrategy(new FlatRateFeeCalculationStrategy());
        double fee2 = parkingService.checkOut(ticket2.getTicketId());
        System.out.println(String.format("💵 Total Fee: $%.2f", fee2));
        
        System.out.println(parkingService.getParkingSummary());
        
        // ===== DEMO 4: Concurrent Operations =====
        System.out.println("\n🔄 DEMO 4: Concurrent Vehicle Operations");
        System.out.println("-".repeat(60));
        demonstrateConcurrentOperations(parkingService);
        
        // ===== DEMO 5: Error Handling =====
        System.out.println("\n⚠️  DEMO 5: Error Handling Scenarios");
        System.out.println("-".repeat(60));
        demonstrateErrorHandling(parkingService);
        
        // ===== DEMO 6: Real-time Availability Updates =====
        System.out.println("\n📊 DEMO 6: Real-time Availability Tracking");
        System.out.println("-".repeat(60));
        demonstrateAvailabilityUpdates(spotService, parkingService);
        
        // ===== DEMO 7: Multiple Fee Strategies Comparison =====
        System.out.println("\n💵 DEMO 7: Fee Strategy Comparison");
        System.out.println("-".repeat(60));
        demonstrateFeeStrategies(parkingService);
        
        // Final Summary
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FINAL SYSTEM STATUS");
        System.out.println("=".repeat(60));
        System.out.println(parkingService.getParkingSummary());
        
        logger.info("=== Smart Parking Lot System Demo Completed ===");
    }
    
    /**
     * Initialize parking lot with multiple floors and different spot types
     */
    private static void initializeParkingLot(ParkingSpotService spotService) {
        IdGenerator idGen = IdGenerator.getInstance();
        
        // Floor 1 - Ground Floor (Motorcycles and Cars)
        for (int i = 1; i <= 10; i++) {
            String spotId = idGen.generateSpotId(1, "A", i);
            ParkingSpot spot = new ParkingSpot(spotId, 1, "A", SpotType.MOTORCYCLE_SPOT);
            spotService.addSpot(spot);
        }
        
        for (int i = 1; i <= 20; i++) {
            String spotId = idGen.generateSpotId(1, "B", i);
            ParkingSpot spot = new ParkingSpot(spotId, 1, "B", SpotType.CAR_SPOT);
            spotService.addSpot(spot);
        }
        
        // Floor 2 - Cars and Buses
        for (int i = 1; i <= 15; i++) {
            String spotId = idGen.generateSpotId(2, "A", i);
            ParkingSpot spot = new ParkingSpot(spotId, 2, "A", SpotType.CAR_SPOT);
            spotService.addSpot(spot);
        }
        
        for (int i = 1; i <= 5; i++) {
            String spotId = idGen.generateSpotId(2, "B", i);
            ParkingSpot spot = new ParkingSpot(spotId, 2, "B", SpotType.BUS_SPOT);
            spotService.addSpot(spot);
        }
        
        System.out.println("✅ Initialized parking lot:");
        System.out.println("   - Floor 1: 10 Motorcycle spots, 20 Car spots");
        System.out.println("   - Floor 2: 15 Car spots, 5 Bus spots");
        System.out.println("   - Total: 50 parking spots");
    }
    
    /**
     * Display parking ticket information
     */
    private static void displayTicketInfo(ParkingTicket ticket) {
        System.out.println(String.format(
            "   🎫 Ticket %s | Vehicle: %s | Spot: %s | Type: %s",
            ticket.getTicketId(),
            ticket.getLicensePlate(),
            ticket.getSpotId(),
            ticket.getVehicleType()
        ));
    }
    
    /**
     * Demonstrate concurrent operations
     */
    private static void demonstrateConcurrentOperations(ParkingService parkingService) {
        System.out.println("Simulating 5 vehicles arriving simultaneously...\n");
        
        Thread[] threads = new Thread[5];
        
        for (int i = 0; i < 5; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    Vehicle vehicle = VehicleFactory.createCar(
                        "CONCURRENT-" + index, 
                        "Driver " + index, 
                        "555-010" + index
                    );
                    ParkingTicket ticket = parkingService.checkIn(vehicle);
                    System.out.println("   ✅ Thread " + index + " successfully parked: " + 
                                     ticket.getLicensePlate());
                } catch (Exception e) {
                    System.out.println("   ❌ Thread " + index + " failed: " + e.getMessage());
                }
            });
            threads[i].start();
        }
        
        // Wait for all threads to complete
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println("\n✅ All concurrent operations completed successfully!");
    }
    
    /**
     * Demonstrate error handling
     */
    private static void demonstrateErrorHandling(ParkingService parkingService) {
        // Try to check in vehicle that's already parked
        System.out.println("1. Attempting to park already parked vehicle:");
        try {
            Vehicle car = VehicleFactory.createCar("ABC-123", "John Doe", "555-0101");
            parkingService.checkIn(car);
        } catch (IllegalStateException e) {
            System.out.println("   ✅ Correctly caught error: " + e.getMessage());
        }
        
        // Try to check out with invalid ticket
        System.out.println("\n2. Attempting to check out with invalid ticket:");
        try {
            parkingService.checkOut("INVALID-TICKET");
        } catch (IllegalArgumentException e) {
            System.out.println("   ✅ Correctly caught error: " + e.getMessage());
        }
        
        // Try to check out already checked-out vehicle
        System.out.println("\n3. Attempting to double check-out:");
        try {
            // Get a valid ticket that's already checked out
            Vehicle tempCar = VehicleFactory.createCar("TEMP-999", "Temp User", "555-9999");
            ParkingTicket tempTicket = parkingService.checkIn(tempCar);
            parkingService.checkOut(tempTicket.getTicketId());
            parkingService.checkOut(tempTicket.getTicketId()); // Try again
        } catch (IllegalStateException e) {
            System.out.println("   ✅ Correctly caught error: " + e.getMessage());
        }
    }
    
    /**
     * Demonstrate real-time availability updates
     */
    private static void demonstrateAvailabilityUpdates(ParkingSpotService spotService, 
                                                       ParkingService parkingService) {
        System.out.println("Monitoring availability in real-time:\n");
        
        for (int i = 0; i < 3; i++) {
            Vehicle car = VehicleFactory.createCar("AVAIL-" + i, "User " + i, "555-020" + i);
            System.out.println("Before check-in " + (i + 1) + ":");
            System.out.println("   Available CAR spots: " + 
                             spotService.getAvailableSpotCountByType(VehicleType.CAR));
            
            parkingService.checkIn(car);
            
            System.out.println("After check-in " + (i + 1) + ":");
            System.out.println("   Available CAR spots: " + 
                             spotService.getAvailableSpotCountByType(VehicleType.CAR));
            System.out.println();
        }
    }
    
    /**
     * Demonstrate different fee calculation strategies
     */
    private static void demonstrateFeeStrategies(ParkingService parkingService) {
        Vehicle testCar = VehicleFactory.createCar("FEE-TEST", "Test User", "555-0999");
        
        // Test with Hourly Strategy
        System.out.println("Testing Hourly Fee Strategy:");
        parkingService.setFeeCalculationStrategy(new HourlyFeeCalculationStrategy());
        ParkingTicket ticket1 = parkingService.checkIn(testCar);
        double hourlyFee = parkingService.checkOut(ticket1.getTicketId());
        System.out.println("   Fee: $" + String.format("%.2f", hourlyFee));
        
        // Test with Flat Rate Strategy
        System.out.println("\nTesting Flat Rate Fee Strategy:");
        Vehicle testCar2 = VehicleFactory.createCar("FEE-TEST-2", "Test User 2", "555-0998");
        parkingService.setFeeCalculationStrategy(new FlatRateFeeCalculationStrategy());
        ParkingTicket ticket2 = parkingService.checkIn(testCar2);
        double flatFee = parkingService.checkOut(ticket2.getTicketId());
        System.out.println("   Fee: $" + String.format("%.2f", flatFee));
    }
}
