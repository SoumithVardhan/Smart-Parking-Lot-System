# Class Diagram - Smart Parking Lot System

## Overview

This document provides detailed class diagrams for the Smart Parking Lot System, organized by architectural layer and pattern.

## Domain Model Layer

### Core Entities

```
┌─────────────────────────────────────────────────────────────────┐
│                        VEHICLE                                  │
├─────────────────────────────────────────────────────────────────┤
│ - licensePlate: String (final)                                  │
│ - type: VehicleType (final)                                     │
│ - ownerName: String (final)                                     │
│ - ownerPhone: String (final)                                    │
├─────────────────────────────────────────────────────────────────┤
│ + Vehicle(String, VehicleType, String, String)                  │
│ + getLicensePlate(): String                                     │
│ + getType(): VehicleType                                        │
│ + getOwnerName(): String                                        │
│ + getOwnerPhone(): String                                       │
│ + equals(Object): boolean                                       │
│ + hashCode(): int                                               │
│ + toString(): String                                            │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                      PARKING SPOT                               │
├─────────────────────────────────────────────────────────────────┤
│ - spotId: String (final)                                        │
│ - floor: int (final)                                            │
│ - section: String (final)                                       │
│ - spotType: SpotType (final)                                    │
│ - status: SpotStatus                                            │
│ - parkedVehicle: Vehicle                                        │
├─────────────────────────────────────────────────────────────────┤
│ + ParkingSpot(String, int, String, SpotType)                    │
│ + getSpotId(): String                                           │
│ + getFloor(): int                                               │
│ + getSection(): String                                          │
│ + getSpotType(): SpotType                                       │
│ + getStatus(): SpotStatus                                       │
│ + setStatus(SpotStatus): void                                   │
│ + getParkedVehicle(): Vehicle                                   │
│ + setParkedVehicle(Vehicle): void                               │
│ + isAvailableFor(VehicleType): boolean                          │
│ + parkVehicle(Vehicle): void                                    │
│ + removeVehicle(): Vehicle                                      │
│ + equals(Object): boolean                                       │
│ + hashCode(): int                                               │
│ + toString(): String                                            │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                      PARKING TICKET                             │
├─────────────────────────────────────────────────────────────────┤
│ - ticketId: String (final)                                      │
│ - licensePlate: String (final)                                  │
│ - spotId: String (final)                                        │
│ - vehicleType: VehicleType (final)                              │
│ - entryTime: LocalDateTime (final)                              │
│ - exitTime: LocalDateTime                                       │
│ - fee: double                                                   │
│ - isPaid: boolean                                               │
├─────────────────────────────────────────────────────────────────┤
│ + ParkingTicket(String, String, String, VehicleType, DateTime)  │
│ + getTicketId(): String                                         │
│ + getLicensePlate(): String                                     │
│ + getSpotId(): String                                           │
│ + getVehicleType(): VehicleType                                 │
│ + getEntryTime(): LocalDateTime                                 │
│ + getExitTime(): LocalDateTime                                  │
│ + setExitTime(LocalDateTime): void                              │
│ + getFee(): double                                              │
│ + setFee(double): void                                          │
│ + isPaid(): boolean                                             │
│ + markAsPaid(): void                                            │
│ + getParkingDurationInHours(): long                             │
│ + getParkingDurationInMinutes(): long                           │
│ + equals(Object): boolean                                       │
│ + hashCode(): int                                               │
│ + toString(): String                                            │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                      PARKING FLOOR                              │
├─────────────────────────────────────────────────────────────────┤
│ - floorNumber: int (final)                                      │
│ - spots: Map<String, ParkingSpot>                               │
│ - availableSpotsByType: Map<VehicleType, Integer>               │
├─────────────────────────────────────────────────────────────────┤
│ + ParkingFloor(int)                                             │
│ + getFloorNumber(): int                                         │
│ + addSpot(ParkingSpot): void                                    │
│ + getSpot(String): ParkingSpot                                  │
│ + getAllSpots(): List<ParkingSpot>                              │
│ + getAvailableSpotsForType(VehicleType): List<ParkingSpot>      │
│ + getAvailableSpotCount(VehicleType): int                       │
│ + updateAvailableSpotCount(ParkingSpot, Status, Status): void   │
│ + hasAvailableSpot(VehicleType): boolean                        │
│ + toString(): String                                            │
└─────────────────────────────────────────────────────────────────┘
```

### Enumerations

```
┌─────────────────────────┐
│   «enumeration»         │
│    VehicleType          │
├─────────────────────────┤
│ MOTORCYCLE              │
│ CAR                     │
│ BUS                     │
├─────────────────────────┤
│ - size: int             │
│ - rateMultiplier: double│
├─────────────────────────┤
│ + getSize(): int        │
│ + getRateMultiplier()   │
└─────────────────────────┘

┌─────────────────────────┐
│   «enumeration»         │
│      SpotType           │
├─────────────────────────┤
│ MOTORCYCLE_SPOT         │
│ CAR_SPOT                │
│ BUS_SPOT                │
├─────────────────────────┤
│ - supportedVehicleType  │
├─────────────────────────┤
│ + getSupportedType()    │
│ + canAccommodate()      │
└─────────────────────────┘

┌─────────────────────────┐
│   «enumeration»         │
│     SpotStatus          │
├─────────────────────────┤
│ AVAILABLE               │
│ OCCUPIED                │
│ RESERVED                │
│ MAINTENANCE             │
└─────────────────────────┘
```

## Repository Layer

```
┌──────────────────────────────────────────────────────────────┐
│              ParkingSpotRepository                           │
├──────────────────────────────────────────────────────────────┤
│ - spots: Map<String, ParkingSpot>                            │
├──────────────────────────────────────────────────────────────┤
│ + addSpot(ParkingSpot): void                                 │
│ + getSpotById(String): Optional<ParkingSpot>                 │
│ + getAllSpots(): List<ParkingSpot>                           │
│ + getAvailableSpotsForType(VehicleType): List<ParkingSpot>   │
│ + getSpotsByFloor(int): List<ParkingSpot>                    │
│ + getSpotsByStatus(SpotStatus): List<ParkingSpot>            │
│ + updateSpot(ParkingSpot): void                              │
│ + removeSpot(String): void                                   │
│ + getAvailableSpotCount(): long                              │
│ + getAvailableSpotCountByType(VehicleType): long             │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│                VehicleRepository                             │
├──────────────────────────────────────────────────────────────┤
│ - vehicles: Map<String, Vehicle>                             │
├──────────────────────────────────────────────────────────────┤
│ + saveVehicle(Vehicle): void                                 │
│ + getVehicleByLicensePlate(String): Optional<Vehicle>        │
│ + getAllVehicles(): List<Vehicle>                            │
│ + removeVehicle(String): void                                │
│ + vehicleExists(String): boolean                             │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│            ParkingTicketRepository                           │
├──────────────────────────────────────────────────────────────┤
│ - tickets: Map<String, ParkingTicket>                        │
│ - licensePlateToTicketId: Map<String, String>                │
├──────────────────────────────────────────────────────────────┤
│ + saveTicket(ParkingTicket): void                            │
│ + getTicketById(String): Optional<ParkingTicket>             │
│ + getActiveTicketByLicensePlate(String): Optional<Ticket>    │
│ + getAllTickets(): List<ParkingTicket>                       │
│ + getActiveTickets(): List<ParkingTicket>                    │
│ + updateTicket(ParkingTicket): void                          │
│ + removeActiveTicketMapping(String): void                    │
│ + getUnpaidTickets(): List<ParkingTicket>                    │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│              ParkingFloorRepository                          │
├──────────────────────────────────────────────────────────────┤
│ - floors: Map<Integer, ParkingFloor>                         │
├──────────────────────────────────────────────────────────────┤
│ + addFloor(ParkingFloor): void                               │
│ + getFloorByNumber(int): Optional<ParkingFloor>              │
│ + getAllFloors(): List<ParkingFloor>                         │
│ + removeFloor(int): void                                     │
│ + getFloorCount(): int                                       │
└──────────────────────────────────────────────────────────────┘
```

## Service Layer

```
┌──────────────────────────────────────────────────────────────┐
│                    ParkingService                            │
│                  «implements Subject»                        │
├──────────────────────────────────────────────────────────────┤
│ - spotService: ParkingSpotService                            │
│ - vehicleService: VehicleService                             │
│ - ticketRepository: ParkingTicketRepository                  │
│ - idGenerator: IdGenerator                                   │
│ - logger: Logger                                             │
│ - feeCalculationStrategy: FeeCalculationStrategy             │
│ - observers: List<Observer>                                  │
│ - lock: ReentrantLock                                        │
├──────────────────────────────────────────────────────────────┤
│ + setFeeCalculationStrategy(FeeCalculationStrategy): void    │
│ + attach(Observer): void                                     │
│ + detach(Observer): void                                     │
│ + notifyObservers(String): void                              │
│ + checkIn(Vehicle): ParkingTicket                            │
│ + checkOut(String): double                                   │
│ + getTicket(String): Optional<ParkingTicket>                 │
│ + getActiveTicketForVehicle(String): Optional<ParkingTicket> │
│ + getActiveTickets(): List<ParkingTicket>                    │
│ + getParkingSummary(): String                                │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│                  ParkingSpotService                          │
├──────────────────────────────────────────────────────────────┤
│ - spotRepository: ParkingSpotRepository                      │
│ - floorRepository: ParkingFloorRepository                    │
│ - allocationStrategy: SpotAllocationStrategy                 │
│ - logger: Logger                                             │
├──────────────────────────────────────────────────────────────┤
│ + setAllocationStrategy(SpotAllocationStrategy): void        │
│ + addSpot(ParkingSpot): void                                 │
│ + findAvailableSpot(VehicleType): Optional<ParkingSpot>      │
│ + getSpotById(String): Optional<ParkingSpot>                 │
│ + updateSpotStatus(String, SpotStatus): void                 │
│ + getAvailableSpotCount(): long                              │
│ + getAvailableSpotCountByType(VehicleType): long             │
│ + getAllSpots(): List<ParkingSpot>                           │
│ + getSpotsByFloor(int): List<ParkingSpot>                    │
│ + getAvailabilitySummary(): String                           │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│                    VehicleService                            │
├──────────────────────────────────────────────────────────────┤
│ - vehicleRepository: VehicleRepository                       │
│ - logger: Logger                                             │
├──────────────────────────────────────────────────────────────┤
│ + registerVehicle(Vehicle): void                             │
│ + getVehicleByLicensePlate(String): Optional<Vehicle>        │
│ + getAllVehicles(): List<Vehicle>                            │
│ + vehicleExists(String): boolean                             │
│ + removeVehicle(String): void                                │
└──────────────────────────────────────────────────────────────┘
```

## Strategy Pattern Implementation

### Spot Allocation Strategies

```
┌──────────────────────────────────────────────────────────────┐
│              «interface»                                     │
│         SpotAllocationStrategy                               │
├──────────────────────────────────────────────────────────────┤
│ + findSpot(List<ParkingSpot>, VehicleType)                   │
│   : Optional<ParkingSpot>                                    │
└──────────────────────────────────────────────────────────────┘
                            △
                            │ implements
        ┌───────────────────┼───────────────────┐
        │                   │                   │
┌───────────────┐  ┌────────────────┐  ┌───────────────┐
│ NearestSpot   │  │   BestFit      │  │  RandomSpot   │
│  Strategy     │  │   Strategy     │  │   Strategy    │
├───────────────┤  ├────────────────┤  ├───────────────┤
│ + findSpot()  │  │ + findSpot()   │  │ + findSpot()  │
└───────────────┘  └────────────────┘  └───────────────┘
   Finds closest     Finds smallest      Random selection
   available spot    suitable spot       for load balance
```

### Fee Calculation Strategies

```
┌──────────────────────────────────────────────────────────────┐
│              «interface»                                     │
│         FeeCalculationStrategy                               │
├──────────────────────────────────────────────────────────────┤
│ + calculateFee(ParkingTicket): double                        │
└──────────────────────────────────────────────────────────────┘
                            △
                            │ implements
        ┌───────────────────┴───────────────────┐
        │                                       │
┌───────────────────┐              ┌────────────────────┐
│   HourlyFee       │              │   FlatRateFee      │
│   Strategy        │              │   Strategy         │
├───────────────────┤              ├────────────────────┤
│ + calculateFee()  │              │ + calculateFee()   │
└───────────────────┘              └────────────────────┘
  Charges per hour                   Fixed rate fee
  with vehicle multiplier            with vehicle multiplier
```

## Observer Pattern Implementation

```
┌──────────────────────────────┐      ┌─────────────────────────┐
│      «interface»             │      │     «interface»         │
│        Observer              │      │       Subject           │
├──────────────────────────────┤      ├─────────────────────────┤
│ + update(String): void       │      │ + attach(Observer)      │
└──────────────────────────────┘      │ + detach(Observer)      │
              △                        │ + notifyObservers()     │
              │                        └─────────────────────────┘
              │ implements                       △
              │                                  │ implements
    ┌─────────┴──────────┬─────────────────────┴───────────┐
    │                    │                                  │
┌───────────────┐  ┌─────────────┐              ┌──────────────────┐
│ EmailNotif    │  │  SMSNotif   │              │ ParkingService   │
│ Observer      │  │  Observer   │              │                  │
├───────────────┤  ├─────────────┤              ├──────────────────┤
│ - email       │  │ - phone     │              │ - observers:     │
├───────────────┤  ├─────────────┤              │   List<Observer> │
│ + update()    │  │ + update()  │              ├──────────────────┤
└───────────────┘  └─────────────┘              │ + attach()       │
                                                 │ + detach()       │
┌───────────────┐                                │ + notifyObservers│
│ DisplayNotif  │                                └──────────────────┘
│ Observer      │
├───────────────┤
│ - displayId   │
├───────────────┤
│ + update()    │
└───────────────┘
```

## Factory Pattern Implementation

```
┌──────────────────────────────────────────────────────────────┐
│                    VehicleFactory                            │
├──────────────────────────────────────────────────────────────┤
│ + createMotorcycle(String, String, String): Vehicle          │
│ + createCar(String, String, String): Vehicle                 │
│ + createBus(String, String, String): Vehicle                 │
│ + createVehicle(String, VehicleType, String, String): Vehicle│
└──────────────────────────────────────────────────────────────┘
                            │
                            │ creates
                            ▼
                   ┌─────────────────┐
                   │     Vehicle     │
                   └─────────────────┘
```

## Utility Classes (Singleton Pattern)

```
┌─────────────────────────────────┐    ┌────────────────────────┐
│         Logger                  │    │      IdGenerator       │
│      «Singleton»                │    │     «Singleton»        │
├─────────────────────────────────┤    ├────────────────────────┤
│ - instance: Logger (static)     │    │ - instance: IdGenerator│
│ - formatter: DateTimeFormatter  │    │ - ticketCounter: Atomic│
├─────────────────────────────────┤    │ - spotCounter: Atomic  │
│ + getInstance(): Logger (static)│    ├────────────────────────┤
│ + info(String): void            │    │ + getInstance()        │
│ + warn(String): void            │    │ + generateTicketId()   │
│ + error(String): void           │    │ + generateSpotId()     │
│ + debug(String): void           │    └────────────────────────┘
└─────────────────────────────────┘
```

## System Flow Diagram

```
┌─────────┐
│ Vehicle │ arrives
└────┬────┘
     │
     ▼
┌──────────────────┐
│ ParkingService   │──────────────┐
│   .checkIn()     │              │
└────┬─────────────┘              │
     │                            │
     ▼                            ▼
┌──────────────────┐        ┌─────────────┐
│ ParkingSpotService│        │ Observers   │
│ .findAvailableSpot│        │ (Notify)    │
└────┬─────────────┘        └─────────────┘
     │
     ▼
┌──────────────────┐
│ SpotAllocation   │
│    Strategy      │
└────┬─────────────┘
     │
     ▼
┌──────────────────┐
│  ParkingSpot     │
│  .parkVehicle()  │
└────┬─────────────┘
     │
     ▼
┌──────────────────┐
│ ParkingTicket    │
│   (Generated)    │
└──────────────────┘
```

---

**Note**: All relationships shown use standard UML notation:
- `△` = implements/extends
- `◄─` = association
- `│` = dependency
- `▼` = creates/uses
