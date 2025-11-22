# Smart Parking Lot System - Low Level Design

A comprehensive Smart Parking Lot Management System implemented in Java, demonstrating Object-Oriented Programming principles, SOLID principles, and multiple design patterns. This system efficiently manages parking operations for multi-floor parking lots with automated spot allocation, real-time tracking, and dynamic fee calculation.

## 📋 Table of Contents
- [Features](#features)
- [Architecture](#architecture)
- [Design Patterns](#design-patterns)
- [SOLID Principles](#solid-principles)
- [Class Diagram](#class-diagram)
- [Project Structure](#project-structure)
- [Setup and Installation](#setup-and-installation)
- [Usage](#usage)
- [Concurrency Handling](#concurrency-handling)
- [Key Components](#key-components)

## ✨ Features

### Core Features
- **Automated Spot Allocation**: Intelligently assigns parking spots based on vehicle size (Motorcycle, Car, Bus)
- **Check-In/Check-Out Management**: Records entry and exit times with unique ticket generation
- **Dynamic Fee Calculation**: Calculates fees based on parking duration and vehicle type
- **Real-Time Availability**: Updates parking spot availability in real-time
- **Multi-Floor Support**: Manages multiple parking floors with different sections

### Advanced Features
- **Multiple Allocation Strategies**: Nearest spot, best fit, and random allocation
- **Flexible Fee Strategies**: Hourly rates and flat rate options
- **Notification System**: Email, SMS, and display notifications for parking events
- **Thread-Safe Operations**: Handles concurrent vehicle entry/exit
- **Comprehensive Error Handling**: Validates operations and provides meaningful error messages

## 🏗️ Architecture

The system follows a layered architecture with clear separation of concerns:

```
┌─────────────────────────────────────┐
│     Presentation Layer (Main)       │
├─────────────────────────────────────┤
│        Service Layer                │
│  (Business Logic & Orchestration)   │
├─────────────────────────────────────┤
│       Repository Layer              │
│     (Data Access & Storage)         │
├─────────────────────────────────────┤
│         Model Layer                 │
│    (Domain Entities & DTOs)         │
└─────────────────────────────────────┘
```

## 🎨 Design Patterns

### 1. Strategy Pattern
**Locations**: 
- `com.parking.strategy.SpotAllocationStrategy` - For parking spot allocation
- `com.parking.strategy.FeeCalculationStrategy` - For fee calculation

**Implementation**:
```java
// Spot Allocation Strategies
spotService.setAllocationStrategy(new NearestSpotStrategy());
spotService.setAllocationStrategy(new BestFitStrategy());
spotService.setAllocationStrategy(new RandomSpotStrategy());

// Fee Calculation Strategies
parkingService.setFeeCalculationStrategy(new HourlyFeeCalculationStrategy());
parkingService.setFeeCalculationStrategy(new FlatRateFeeCalculationStrategy());
```

**Benefits**: Allows runtime switching of algorithms without modifying code

### 2. Observer Pattern
**Location**: `com.parking.observer.*`

**Implementation**:
```java
parkingService.attach(new EmailNotificationObserver("admin@parking.com"));
parkingService.attach(new SMSNotificationObserver("+1-555-0100"));
parkingService.attach(new DisplayNotificationObserver("Main-Display"));
```

**Benefits**: Decouples notification logic from business logic, allows multiple notification channels

### 3. Factory Pattern
**Location**: `com.parking.factory.VehicleFactory`

**Implementation**:
```java
Vehicle car = VehicleFactory.createCar("ABC-123", "John Doe", "555-0101");
Vehicle motorcycle = VehicleFactory.createMotorcycle("MTR-456", "Bob", "555-0102");
Vehicle bus = VehicleFactory.createBus("BUS-001", "Transit Co", "555-0103");
```

**Benefits**: Centralizes object creation, ensures consistency

### 4. Singleton Pattern
**Locations**:
- `com.parking.util.Logger` - System-wide logging
- `com.parking.util.IdGenerator` - Unique ID generation

**Implementation**:
```java
Logger logger = Logger.getInstance();
IdGenerator idGen = IdGenerator.getInstance();
```

**Benefits**: Ensures single instance, global access point

### 5. Repository Pattern
**Location**: `com.parking.repository.*`

**Benefits**: Abstracts data access logic, provides collection-like interface

## 🎯 SOLID Principles

### Single Responsibility Principle (SRP)
Each class has a single, well-defined responsibility:
- `ParkingService`: Manages parking operations (check-in/check-out)
- `ParkingSpotService`: Manages parking spots
- `VehicleService`: Manages vehicles
- `ParkingTicket`: Represents a parking transaction

### Open/Closed Principle (OCP)
The system is open for extension but closed for modification:
- New spot allocation strategies can be added without modifying existing code
- New fee calculation strategies can be added independently
- New observer types can be added without changing the subject

### Liskov Substitution Principle (LSP)
All strategy implementations can be substituted for their base interfaces:
- Any `SpotAllocationStrategy` implementation can replace another
- Any `FeeCalculationStrategy` implementation can replace another
- Any `Observer` implementation can replace another

### Interface Segregation Principle (ISP)
Interfaces are client-specific and focused:
- `Observer`: Only contains update method
- `Subject`: Only contains attach/detach/notify methods
- `SpotAllocationStrategy`: Only contains findSpot method
- `FeeCalculationStrategy`: Only contains calculateFee method

### Dependency Inversion Principle (DIP)
High-level modules depend on abstractions:
- Services depend on repository interfaces
- ParkingService depends on strategy interfaces
- Notification system depends on Observer interface

## 📊 Class Diagram

```
┌──────────────────────────────────────────────────────────────┐
│                     DOMAIN MODEL                             │
└──────────────────────────────────────────────────────────────┘

┌──────────────────┐         ┌──────────────────┐
│     Vehicle      │         │   ParkingSpot    │
├──────────────────┤         ├──────────────────┤
│ -licensePlate    │         │ -spotId          │
│ -type            │         │ -floor           │
│ -ownerName       │         │ -section         │
│ -ownerPhone      │         │ -spotType        │
├──────────────────┤         │ -status          │
│ +getters()       │         │ -parkedVehicle   │
└──────────────────┘         ├──────────────────┤
        │                    │ +parkVehicle()   │
        │                    │ +removeVehicle() │
        └────────────────────│ +isAvailableFor()│
                             └──────────────────┘
                                     │
                                     │ has
                                     ▼
                            ┌──────────────────┐
                            │  ParkingTicket   │
                            ├──────────────────┤
                            │ -ticketId        │
                            │ -licensePlate    │
                            │ -spotId          │
                            │ -vehicleType     │
                            │ -entryTime       │
                            │ -exitTime        │
                            │ -fee             │
                            ├──────────────────┤
                            │ +calculateDuration│
                            └──────────────────┘

┌──────────────────────────────────────────────────────────────┐
│                    DESIGN PATTERNS                           │
└──────────────────────────────────────────────────────────────┘

STRATEGY PATTERN - Spot Allocation:
┌─────────────────────────┐
│     «interface»         │
│  SpotAllocationStrategy │
├─────────────────────────┤
│  +findSpot()            │
└─────────────────────────┘
           △
           │ implements
           ├───────────────────────┬──────────────────┐
           │                       │                  │
┌──────────────────┐  ┌─────────────────┐  ┌────────────────┐
│ NearestSpot      │  │  BestFit        │  │  RandomSpot    │
│ Strategy         │  │  Strategy       │  │  Strategy      │
└──────────────────┘  └─────────────────┘  └────────────────┘

STRATEGY PATTERN - Fee Calculation:
┌─────────────────────────┐
│      «interface»        │
│  FeeCalculationStrategy │
├─────────────────────────┤
│  +calculateFee()        │
└─────────────────────────┘
           △
           │ implements
           ├───────────────────────┐
           │                       │
┌──────────────────┐  ┌─────────────────────┐
│  HourlyFee       │  │  FlatRateFee        │
│  Strategy        │  │  Strategy           │
└──────────────────┘  └─────────────────────┘

OBSERVER PATTERN:
┌─────────────────┐        ┌─────────────────┐
│  «interface»    │        │  «interface»    │
│    Observer     │        │    Subject      │
├─────────────────┤        ├─────────────────┤
│  +update()      │        │  +attach()      │
└─────────────────┘        │  +detach()      │
        △                  │  +notify()      │
        │                  └─────────────────┘
        │ implements               △
        │                          │ implements
┌───────┴──────────┬──────────────┴────────────┐
│                  │                            │
┌──────────────┐  ┌──────────────┐  ┌─────────────────┐
│ EmailNotif   │  │  SMSNotif    │  │ ParkingService  │
│ Observer     │  │  Observer    │  │                 │
└──────────────┘  └──────────────┘  └─────────────────┘

FACTORY PATTERN:
┌─────────────────┐
│ VehicleFactory  │
├─────────────────┤
│ +createCar()    │
│ +createMotorcycle│
│ +createBus()    │
└─────────────────┘
        │ creates
        ▼
┌─────────────────┐
│    Vehicle      │
└─────────────────┘

┌──────────────────────────────────────────────────────────────┐
│                    SERVICE LAYER                             │
└──────────────────────────────────────────────────────────────┘

┌─────────────────────────┐   ┌──────────────────────┐
│   ParkingService        │   │  ParkingSpotService  │
├─────────────────────────┤   ├──────────────────────┤
│ +checkIn()              │   │ +addSpot()           │
│ +checkOut()             │   │ +findAvailableSpot() │
│ +getTicket()            │   │ +updateSpotStatus()  │
│ +getActiveTickets()     │   │ +getAvailability()   │
└─────────────────────────┘   └──────────────────────┘
            │                           │
            └──────────┬────────────────┘
                       │ uses
                       ▼
            ┌──────────────────────┐
            │   VehicleService     │
            ├──────────────────────┤
            │ +registerVehicle()   │
            │ +getVehicle()        │
            │ +vehicleExists()     │
            └──────────────────────┘
```

## 📁 Project Structure

```
Smart Parking Lot System/
│
├── src/
│   └── com/
│       └── parking/
│           ├── SmartParkingLotSystem.java (Main Application)
│           │
│           ├── model/                      # Domain Entities
│           │   ├── Vehicle.java
│           │   ├── ParkingSpot.java
│           │   ├── ParkingTicket.java
│           │   ├── ParkingFloor.java
│           │   ├── VehicleType.java        (Enum)
│           │   ├── SpotType.java           (Enum)
│           │   └── SpotStatus.java         (Enum)
│           │
│           ├── repository/                 # Data Access Layer
│           │   ├── VehicleRepository.java
│           │   ├── ParkingSpotRepository.java
│           │   ├── ParkingTicketRepository.java
│           │   └── ParkingFloorRepository.java
│           │
│           ├── service/                    # Business Logic Layer
│           │   ├── ParkingService.java
│           │   ├── ParkingSpotService.java
│           │   └── VehicleService.java
│           │
│           ├── factory/                    # Factory Pattern
│           │   └── VehicleFactory.java
│           │
│           ├── strategy/                   # Strategy Pattern
│           │   ├── SpotAllocationStrategy.java      (Interface)
│           │   ├── NearestSpotStrategy.java
│           │   ├── BestFitStrategy.java
│           │   ├── RandomSpotStrategy.java
│           │   ├── FeeCalculationStrategy.java      (Interface)
│           │   ├── HourlyFeeCalculationStrategy.java
│           │   └── FlatRateFeeCalculationStrategy.java
│           │
│           ├── observer/                   # Observer Pattern
│           │   ├── Observer.java           (Interface)
│           │   ├── Subject.java            (Interface)
│           │   ├── EmailNotificationObserver.java
│           │   ├── SMSNotificationObserver.java
│           │   └── DisplayNotificationObserver.java
│           │
│           └── util/                       # Utility Classes
│               ├── Logger.java             (Singleton)
│               └── IdGenerator.java        (Singleton)
│
├── README.md
├── CLASS_DIAGRAM.md
└── COMPILATION_GUIDE.md
```

## 🚀 Setup and Installation

### Prerequisites
- Java 8 or higher
- Git

### Installation Steps

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd "Smart Parking Lot System"
   ```

2. **Compile the project**
   ```bash
   # Compile all Java files
   javac -d bin src/com/parking/**/*.java src/com/parking/*.java
   ```

3. **Run the application**
   ```bash
   java -cp bin com.parking.SmartParkingLotSystem
   ```

### Alternative: Using an IDE
1. Open the project in your IDE (IntelliJ IDEA, Eclipse, or VS Code)
2. Set the source folder as `src`
3. Run `SmartParkingLotSystem.java`

## 💻 Usage

### Basic Operations

#### 1. Initialize Parking Lot
```java
ParkingSpotService spotService = new ParkingSpotService(spotRepo, floorRepo);
ParkingSpot spot = new ParkingSpot("SPOT-F1-A-001", 1, "A", SpotType.CAR_SPOT);
spotService.addSpot(spot);
```

#### 2. Check In a Vehicle
```java
Vehicle car = VehicleFactory.createCar("ABC-123", "John Doe", "555-0101");
ParkingTicket ticket = parkingService.checkIn(car);
System.out.println("Ticket ID: " + ticket.getTicketId());
```

#### 3. Check Out a Vehicle
```java
double fee = parkingService.checkOut(ticketId);
System.out.println("Parking Fee: $" + fee);
```

#### 4. Change Allocation Strategy
```java
// Use nearest spot strategy
spotService.setAllocationStrategy(new NearestSpotStrategy());

// Or use best fit strategy
spotService.setAllocationStrategy(new BestFitStrategy());
```

#### 5. Change Fee Calculation Strategy
```java
// Use hourly fee
parkingService.setFeeCalculationStrategy(new HourlyFeeCalculationStrategy());

// Or use flat rate
parkingService.setFeeCalculationStrategy(new FlatRateFeeCalculationStrategy());
```

#### 6. Add Notification Observers
```java
parkingService.attach(new EmailNotificationObserver("admin@parking.com"));
parkingService.attach(new SMSNotificationObserver("+1-555-0100"));
```

## 🔒 Concurrency Handling

The system implements thread-safe operations for concurrent vehicle entries and exits:

### Features:
- **ReentrantLock**: Ensures mutual exclusion during check-in/check-out
- **ConcurrentHashMap**: Thread-safe data storage in repositories
- **Atomic Operations**: Atomic counters for ID generation

### Example:
```java
// Multiple vehicles can enter simultaneously
ExecutorService executor = Executors.newFixedThreadPool(10);
for (int i = 0; i < 100; i++) {
    executor.submit(() -> {
        Vehicle vehicle = VehicleFactory.createCar("CAR-" + i, "Owner", "555-0000");
        parkingService.checkIn(vehicle);
    });
}
```

## 🔑 Key Components

### Models
- **Vehicle**: Represents a vehicle with license plate, type, and owner information
- **ParkingSpot**: Represents a parking spot with location and availability status
- **ParkingTicket**: Tracks parking session with entry/exit times and fees
- **ParkingFloor**: Manages spots on a specific floor

### Services
- **ParkingService**: Orchestrates check-in/check-out operations
- **ParkingSpotService**: Manages spot allocation and availability
- **VehicleService**: Manages vehicle registration

### Strategies
- **SpotAllocationStrategy**: Defines how spots are assigned
  - NearestSpotStrategy: Assigns closest available spot
  - BestFitStrategy: Assigns smallest suitable spot
  - RandomSpotStrategy: Assigns random suitable spot
- **FeeCalculationStrategy**: Defines fee calculation
  - HourlyFeeCalculationStrategy: Charges per hour
  - FlatRateFeeCalculationStrategy: Fixed fee regardless of duration

### Enums
- **VehicleType**: MOTORCYCLE, CAR, BUS (with size and rate multiplier)
- **SpotType**: MOTORCYCLE_SPOT, CAR_SPOT, BUS_SPOT
- **SpotStatus**: AVAILABLE, OCCUPIED, RESERVED, MAINTENANCE

## 📝 Design Decisions

1. **Immutable IDs**: Entity IDs are final to prevent accidental modification
2. **Thread-Safety**: Uses locks and concurrent collections for multi-threaded access
3. **Strategy Pattern**: Allows runtime algorithm selection without code changes
4. **Observer Pattern**: Decouples notification logic from business logic
5. **Repository Pattern**: Abstracts data access for easy testing and database integration
6. **Factory Pattern**: Centralizes object creation with consistent initialization

## 🧪 Testing

The main class includes comprehensive demonstrations:
- Parking lot initialization
- Vehicle check-in with different strategies
- Vehicle check-out with fee calculation
- Concurrent operations handling
- Error scenarios and validation
- Real-time availability updates
- Fee strategy comparisons

## 🎓 Learning Outcomes

This project demonstrates:
- ✅ Low-level system design
- ✅ SOLID principles application
- ✅ Multiple design patterns
- ✅ Thread-safe concurrent operations
- ✅ Clean architecture
- ✅ Comprehensive error handling
- ✅ Real-world problem solving

---

**Author**: Itachi  
**Purpose**: System Design Interview Preparation  
**Date**: 2025

**Note**: This is an in-memory implementation for demonstration purposes. For production, integrate with a persistent database and add REST API endpoints.
