package com.parking;

import com.parking.factory.VehicleFactory;
import com.parking.model.*;
import com.parking.observer.*;
import com.parking.repository.*;
import com.parking.service.*;
import com.parking.strategy.*;
import com.parking.util.IdGenerator;

import java.util.Optional;

/**
 * Comprehensive test suite for the Smart Parking Lot System
 * Tests all major functionalities and edge cases
 */
public class TestSuite {
    
    private static int testsPassed = 0;
    private static int testsFailed = 0;
    
    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("SMART PARKING LOT SYSTEM - TEST SUITE");
        System.out.println("=".repeat(70));
        
        // Run all test categories
        testVehicleFactory();
        testParkingSpot();
        testParkingTicket();
        testRepositories();
        testServices();
        testStrategies();
        testObserverPattern();
        testConcurrency();
        testEdgeCases();
        
        // Print summary
        System.out.println("\n" + "=".repeat(70));
        System.out.println("TEST SUMMARY");
        System.out.println("=".repeat(70));
        System.out.println("Tests Passed: " + testsPassed);
        System.out.println("Tests Failed: " + testsFailed);
        System.out.println("Total Tests: " + (testsPassed + testsFailed));
        System.out.println("Success Rate: " + 
                         String.format("%.2f", (testsPassed * 100.0 / (testsPassed + testsFailed))) + "%");
        System.out.println("=".repeat(70));
        
        if (testsFailed == 0) {
            System.out.println("✅ ALL TESTS PASSED!");
        } else {
            System.out.println("❌ SOME TESTS FAILED!");
        }
    }
    
    private static void testVehicleFactory() {
        System.out.println("\n📦 Testing Vehicle Factory Pattern");
        System.out.println("-".repeat(70));
        
        // Test creating different vehicle types
        Vehicle car = VehicleFactory.createCar("TEST-CAR", "Test Owner", "555-0000");
        assertTrue("Car creation", car.getType() == VehicleType.CAR);
        
        Vehicle motorcycle = VehicleFactory.createMotorcycle("TEST-MOTO", "Test Owner", "555-0001");
        assertTrue("Motorcycle creation", motorcycle.getType() == VehicleType.MOTORCYCLE);
        
        Vehicle bus = VehicleFactory.createBus("TEST-BUS", "Test Owner", "555-0002");
        assertTrue("Bus creation", bus.getType() == VehicleType.BUS);
    }
    
    private static void testParkingSpot() {
        System.out.println("\n🅿️  Testing Parking Spot Logic");
        System.out.println("-".repeat(70));
        
        ParkingSpot carSpot = new ParkingSpot("TEST-SPOT-1", 1, "A", SpotType.CAR_SPOT);
        
        // Test initial state
        assertTrue("Spot initially available", carSpot.getStatus() == SpotStatus.AVAILABLE);
        
        // Test vehicle parking
        Vehicle car = VehicleFactory.createCar("PARK-TEST", "Owner", "555-0000");
        carSpot.parkVehicle(car);
        assertTrue("Spot occupied after parking", carSpot.getStatus() == SpotStatus.OCCUPIED);
        assertTrue("Vehicle parked correctly", carSpot.getParkedVehicle().equals(car));
        
        // Test vehicle removal
        Vehicle removed = carSpot.removeVehicle();
        assertTrue("Vehicle removed correctly", removed.equals(car));
        assertTrue("Spot available after removal", carSpot.getStatus() == SpotStatus.AVAILABLE);
        
        // Test accommodation rules
        ParkingSpot motorcycleSpot = new ParkingSpot("TEST-SPOT-2", 1, "A", SpotType.MOTORCYCLE_SPOT);
        assertTrue("Motorcycle spot can fit motorcycle", 
                  motorcycleSpot.isAvailableFor(VehicleType.MOTORCYCLE));
        assertFalse("Motorcycle spot cannot fit car", 
                   motorcycleSpot.isAvailableFor(VehicleType.CAR));
    }
    
    private static void testParkingTicket() {
        System.out.println("\n🎫 Testing Parking Ticket");
        System.out.println("-".repeat(70));
        
        IdGenerator idGen = IdGenerator.getInstance();
        String ticketId = idGen.generateTicketId();
        
        ParkingTicket ticket = new ParkingTicket(
            ticketId, "TICKET-TEST", "SPOT-1", 
            VehicleType.CAR, java.time.LocalDateTime.now()
        );
        
        assertTrue("Ticket created successfully", ticket.getTicketId().equals(ticketId));
        assertTrue("Ticket not paid initially", !ticket.isPaid());
        
        ticket.markAsPaid();
        assertTrue("Ticket marked as paid", ticket.isPaid());
        
        long duration = ticket.getParkingDurationInMinutes();
        assertTrue("Duration calculated", duration >= 0);
    }
    
    private static void testRepositories() {
        System.out.println("\n🗄️  Testing Repository Layer");
        System.out.println("-".repeat(70));
        
        // Test VehicleRepository
        VehicleRepository vehicleRepo = new VehicleRepository();
        Vehicle vehicle = VehicleFactory.createCar("REPO-TEST", "Owner", "555-0000");
        
        vehicleRepo.saveVehicle(vehicle);
        Optional<Vehicle> retrieved = vehicleRepo.getVehicleByLicensePlate("REPO-TEST");
        assertTrue("Vehicle saved and retrieved", retrieved.isPresent());
        assertTrue("Vehicle data correct", retrieved.get().equals(vehicle));
        
        // Test ParkingSpotRepository
        ParkingSpotRepository spotRepo = new ParkingSpotRepository();
        ParkingSpot spot = new ParkingSpot("REPO-SPOT", 1, "A", SpotType.CAR_SPOT);
        
        spotRepo.addSpot(spot);
        Optional<ParkingSpot> retrievedSpot = spotRepo.getSpotById("REPO-SPOT");
        assertTrue("Spot saved and retrieved", retrievedSpot.isPresent());
        
        long availableCount = spotRepo.getAvailableSpotCountByType(VehicleType.CAR);
        assertTrue("Available spot count correct", availableCount == 1);
    }
    
    private static void testServices() {
        System.out.println("\n⚙️  Testing Service Layer");
        System.out.println("-".repeat(70));
        
        // Setup
        ParkingSpotRepository spotRepo = new ParkingSpotRepository();
        VehicleRepository vehicleRepo = new VehicleRepository();
        ParkingTicketRepository ticketRepo = new ParkingTicketRepository();
        ParkingFloorRepository floorRepo = new ParkingFloorRepository();
        
        ParkingSpotService spotService = new ParkingSpotService(spotRepo, floorRepo);
        VehicleService vehicleService = new VehicleService(vehicleRepo);
        ParkingService parkingService = new ParkingService(spotService, vehicleService, ticketRepo);
        
        // Add test spots
        ParkingSpot spot1 = new ParkingSpot("SERVICE-SPOT-1", 1, "A", SpotType.CAR_SPOT);
        ParkingSpot spot2 = new ParkingSpot("SERVICE-SPOT-2", 1, "A", SpotType.MOTORCYCLE_SPOT);
        spotService.addSpot(spot1);
        spotService.addSpot(spot2);
        
        // Test check-in
        Vehicle testCar = VehicleFactory.createCar("SERVICE-CAR", "Owner", "555-0000");
        ParkingTicket ticket = parkingService.checkIn(testCar);
        assertTrue("Check-in successful", ticket != null);
        assertTrue("Ticket has ID", ticket.getTicketId() != null);
        
        // Test spot allocation
        long availableCarSpots = spotService.getAvailableSpotCountByType(VehicleType.CAR);
        assertTrue("Available spots decreased", availableCarSpots == 0);
        
        // Test check-out
        double fee = parkingService.checkOut(ticket.getTicketId());
        assertTrue("Check-out successful", fee >= 0);
        
        // Verify spot freed
        availableCarSpots = spotService.getAvailableSpotCountByType(VehicleType.CAR);
        assertTrue("Spot freed after checkout", availableCarSpots == 1);
    }
    
    private static void testStrategies() {
        System.out.println("\n🎯 Testing Strategy Patterns");
        System.out.println("-".repeat(70));
        
        // Setup test environment
        ParkingSpotRepository spotRepo = new ParkingSpotRepository();
        ParkingFloorRepository floorRepo = new ParkingFloorRepository();
        ParkingSpotService spotService = new ParkingSpotService(spotRepo, floorRepo);
        
        // Add spots on different floors
        for (int i = 1; i <= 3; i++) {
            ParkingSpot spot = new ParkingSpot("STRATEGY-F" + i + "-001", i, "A", SpotType.CAR_SPOT);
            spotService.addSpot(spot);
        }
        
        // Test NearestSpotStrategy
        spotService.setAllocationStrategy(new NearestSpotStrategy());
        Optional<ParkingSpot> nearest = spotService.findAvailableSpot(VehicleType.CAR);
        assertTrue("Nearest strategy finds spot", nearest.isPresent());
        assertTrue("Nearest strategy finds floor 1", nearest.get().getFloor() == 1);
        
        // Test BestFitStrategy
        spotService.setAllocationStrategy(new BestFitStrategy());
        Optional<ParkingSpot> bestFit = spotService.findAvailableSpot(VehicleType.CAR);
        assertTrue("Best fit strategy finds spot", bestFit.isPresent());
        
        // Test Fee Calculation Strategies
        IdGenerator idGen = IdGenerator.getInstance();
        ParkingTicket ticket = new ParkingTicket(
            idGen.generateTicketId(), "FEE-TEST", "SPOT-1",
            VehicleType.CAR, java.time.LocalDateTime.now().minusHours(2)
        );
        ticket.setExitTime(java.time.LocalDateTime.now());
        
        HourlyFeeCalculationStrategy hourlyStrategy = new HourlyFeeCalculationStrategy();
        double hourlyFee = hourlyStrategy.calculateFee(ticket);
        assertTrue("Hourly fee calculated", hourlyFee > 0);
        
        FlatRateFeeCalculationStrategy flatStrategy = new FlatRateFeeCalculationStrategy();
        double flatFee = flatStrategy.calculateFee(ticket);
        assertTrue("Flat fee calculated", flatFee > 0);
    }
    
    private static void testObserverPattern() {
        System.out.println("\n👀 Testing Observer Pattern");
        System.out.println("-".repeat(70));
        
        ParkingSpotRepository spotRepo = new ParkingSpotRepository();
        VehicleRepository vehicleRepo = new VehicleRepository();
        ParkingTicketRepository ticketRepo = new ParkingTicketRepository();
        ParkingFloorRepository floorRepo = new ParkingFloorRepository();
        
        ParkingSpotService spotService = new ParkingSpotService(spotRepo, floorRepo);
        VehicleService vehicleService = new VehicleService(vehicleRepo);
        ParkingService parkingService = new ParkingService(spotService, vehicleService, ticketRepo);
        
        // Add observers
        TestObserver observer1 = new TestObserver("Observer1");
        TestObserver observer2 = new TestObserver("Observer2");
        
        parkingService.attach(observer1);
        parkingService.attach(observer2);
        
        // Add a spot and test vehicle
        ParkingSpot spot = new ParkingSpot("OBS-SPOT", 1, "A", SpotType.CAR_SPOT);
        spotService.addSpot(spot);
        
        // Trigger notification
        Vehicle car = VehicleFactory.createCar("OBS-CAR", "Owner", "555-0000");
        observer1.reset();
        observer2.reset();
        
        parkingService.checkIn(car);
        
        assertTrue("Observer 1 notified", observer1.wasNotified);
        assertTrue("Observer 2 notified", observer2.wasNotified);
    }
    
    private static void testConcurrency() {
        System.out.println("\n🔄 Testing Concurrency");
        System.out.println("-".repeat(70));
        
        ParkingSpotRepository spotRepo = new ParkingSpotRepository();
        VehicleRepository vehicleRepo = new VehicleRepository();
        ParkingTicketRepository ticketRepo = new ParkingTicketRepository();
        ParkingFloorRepository floorRepo = new ParkingFloorRepository();
        
        ParkingSpotService spotService = new ParkingSpotService(spotRepo, floorRepo);
        VehicleService vehicleService = new VehicleService(vehicleRepo);
        ParkingService parkingService = new ParkingService(spotService, vehicleService, ticketRepo);
        
        // Add multiple spots
        for (int i = 1; i <= 10; i++) {
            ParkingSpot spot = new ParkingSpot("CONC-SPOT-" + i, 1, "A", SpotType.CAR_SPOT);
            spotService.addSpot(spot);
        }
        
        // Launch concurrent check-ins
        Thread[] threads = new Thread[10];
        final boolean[] success = new boolean[10];
        
        for (int i = 0; i < 10; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    Vehicle car = VehicleFactory.createCar("CONC-" + index, "Owner", "555-000" + index);
                    parkingService.checkIn(car);
                    success[index] = true;
                } catch (Exception e) {
                    success[index] = false;
                }
            });
            threads[i].start();
        }
        
        // Wait for all threads
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        // Count successes
        int successCount = 0;
        for (boolean s : success) {
            if (s) successCount++;
        }
        
        assertTrue("All concurrent check-ins successful", successCount == 10);
    }
    
    private static void testEdgeCases() {
        System.out.println("\n⚠️  Testing Edge Cases");
        System.out.println("-".repeat(70));
        
        ParkingSpotRepository spotRepo = new ParkingSpotRepository();
        VehicleRepository vehicleRepo = new VehicleRepository();
        ParkingTicketRepository ticketRepo = new ParkingTicketRepository();
        ParkingFloorRepository floorRepo = new ParkingFloorRepository();
        
        ParkingSpotService spotService = new ParkingSpotService(spotRepo, floorRepo);
        VehicleService vehicleService = new VehicleService(vehicleRepo);
        ParkingService parkingService = new ParkingService(spotService, vehicleService, ticketRepo);
        
        // Test 1: No available spots
        try {
            Vehicle car = VehicleFactory.createCar("EDGE-1", "Owner", "555-0000");
            parkingService.checkIn(car);
            assertFalse("Should throw exception when no spots available", true);
        } catch (IllegalStateException e) {
            assertTrue("Correct exception for no spots", true);
        }
        
        // Test 2: Double check-in
        ParkingSpot spot = new ParkingSpot("EDGE-SPOT", 1, "A", SpotType.CAR_SPOT);
        spotService.addSpot(spot);
        
        Vehicle car = VehicleFactory.createCar("EDGE-2", "Owner", "555-0001");
        parkingService.checkIn(car);
        
        try {
            parkingService.checkIn(car);
            assertFalse("Should not allow double check-in", true);
        } catch (IllegalStateException e) {
            assertTrue("Correct exception for double check-in", true);
        }
        
        // Test 3: Invalid checkout
        try {
            parkingService.checkOut("INVALID-TICKET");
            assertFalse("Should throw exception for invalid ticket", true);
        } catch (IllegalArgumentException e) {
            assertTrue("Correct exception for invalid ticket", true);
        }
    }
    
    // Helper test observer class
    static class TestObserver implements Observer {
        private String name;
        boolean wasNotified = false;
        
        public TestObserver(String name) {
            this.name = name;
        }
        
        public void reset() {
            wasNotified = false;
        }
        
        @Override
        public void update(String message) {
            wasNotified = true;
        }
    }
    
    // Helper assertion methods
    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            testsPassed++;
            System.out.println("  ✅ PASS: " + testName);
        } else {
            testsFailed++;
            System.out.println("  ❌ FAIL: " + testName);
        }
    }
    
    private static void assertFalse(String testName, boolean condition) {
        assertTrue(testName, !condition);
    }
}
