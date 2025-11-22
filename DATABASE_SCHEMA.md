# Database Schema Design - Smart Parking Lot System

## Overview

This document provides the database schema design for migrating the in-memory Smart Parking Lot System to a persistent database solution (MySQL/PostgreSQL).

## Entity Relationship Diagram

```
┌──────────────┐         ┌──────────────────┐         ┌──────────────┐
│   VEHICLE    │         │  PARKING_TICKET  │         │ PARKING_SPOT │
├──────────────┤         ├──────────────────┤         ├──────────────┤
│ license_plate│◄────────│ license_plate FK │         │ spot_id PK   │
│ vehicle_type │         │ ticket_id PK     │────────►│ floor        │
│ owner_name   │         │ spot_id FK       │         │ section      │
│ owner_phone  │         │ entry_time       │         │ spot_type    │
│ created_at   │         │ exit_time        │         │ status       │
│ updated_at   │         │ fee              │         │ created_at   │
└──────────────┘         │ is_paid          │         │ updated_at   │
                         │ created_at       │         └──────────────┘
                         └──────────────────┘                │
                                                             │
                         ┌──────────────────┐               │
                         │  PARKING_FLOOR   │               │
                         ├──────────────────┤               │
                         │ floor_number PK  │◄──────────────┘
                         │ total_spots      │
                         │ available_spots  │
                         │ created_at       │
                         │ updated_at       │
                         └──────────────────┘
```

## Table Definitions

### 1. VEHICLE Table

Stores vehicle information.

```sql
CREATE TABLE vehicle (
    license_plate VARCHAR(20) PRIMARY KEY,
    vehicle_type ENUM('MOTORCYCLE', 'CAR', 'BUS') NOT NULL,
    owner_name VARCHAR(100) NOT NULL,
    owner_phone VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_vehicle_type (vehicle_type),
    INDEX idx_owner_name (owner_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 2. PARKING_FLOOR Table

Stores parking floor information.

```sql
CREATE TABLE parking_floor (
    floor_number INT PRIMARY KEY,
    total_spots INT NOT NULL DEFAULT 0,
    available_motorcycle_spots INT NOT NULL DEFAULT 0,
    available_car_spots INT NOT NULL DEFAULT 0,
    available_bus_spots INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CHECK (floor_number >= 0),
    CHECK (total_spots >= 0),
    CHECK (available_motorcycle_spots >= 0),
    CHECK (available_car_spots >= 0),
    CHECK (available_bus_spots >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 3. PARKING_SPOT Table

Stores individual parking spot information.

```sql
CREATE TABLE parking_spot (
    spot_id VARCHAR(50) PRIMARY KEY,
    floor INT NOT NULL,
    section VARCHAR(10) NOT NULL,
    spot_type ENUM('MOTORCYCLE_SPOT', 'CAR_SPOT', 'BUS_SPOT') NOT NULL,
    status ENUM('AVAILABLE', 'OCCUPIED', 'RESERVED', 'MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    parked_vehicle_license VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (floor) REFERENCES parking_floor(floor_number) ON DELETE CASCADE,
    FOREIGN KEY (parked_vehicle_license) REFERENCES vehicle(license_plate) ON DELETE SET NULL,
    
    INDEX idx_floor (floor),
    INDEX idx_section (section),
    INDEX idx_spot_type (spot_type),
    INDEX idx_status (status),
    INDEX idx_floor_type_status (floor, spot_type, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 4. PARKING_TICKET Table

Stores parking transaction records.

```sql
CREATE TABLE parking_ticket (
    ticket_id VARCHAR(50) PRIMARY KEY,
    license_plate VARCHAR(20) NOT NULL,
    spot_id VARCHAR(50) NOT NULL,
    vehicle_type ENUM('MOTORCYCLE', 'CAR', 'BUS') NOT NULL,
    entry_time TIMESTAMP NOT NULL,
    exit_time TIMESTAMP NULL,
    fee DECIMAL(10, 2) DEFAULT 0.00,
    is_paid BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (license_plate) REFERENCES vehicle(license_plate) ON DELETE CASCADE,
    FOREIGN KEY (spot_id) REFERENCES parking_spot(spot_id) ON DELETE CASCADE,
    
    INDEX idx_license_plate (license_plate),
    INDEX idx_spot_id (spot_id),
    INDEX idx_entry_time (entry_time),
    INDEX idx_exit_time (exit_time),
    INDEX idx_is_paid (is_paid),
    INDEX idx_active_tickets (license_plate, exit_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 5. PARKING_TRANSACTION_LOG Table (Audit Trail)

Stores all parking-related events for auditing.

```sql
CREATE TABLE parking_transaction_log (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id VARCHAR(50),
    event_type ENUM('CHECK_IN', 'CHECK_OUT', 'PAYMENT', 'SPOT_CHANGE', 'CANCELLATION') NOT NULL,
    event_description TEXT,
    event_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    performed_by VARCHAR(100),
    
    FOREIGN KEY (ticket_id) REFERENCES parking_ticket(ticket_id) ON DELETE SET NULL,
    
    INDEX idx_ticket_id (ticket_id),
    INDEX idx_event_type (event_type),
    INDEX idx_event_time (event_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 6. SYSTEM_CONFIG Table

Stores system configuration parameters.

```sql
CREATE TABLE system_config (
    config_key VARCHAR(100) PRIMARY KEY,
    config_value TEXT NOT NULL,
    description TEXT,
    data_type ENUM('STRING', 'INTEGER', 'DECIMAL', 'BOOLEAN', 'JSON') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert default configurations
INSERT INTO system_config (config_key, config_value, description, data_type) VALUES
('hourly_base_rate', '10.00', 'Base rate per hour in USD', 'DECIMAL'),
('flat_rate', '20.00', 'Flat rate fee in USD', 'DECIMAL'),
('minimum_fee', '5.00', 'Minimum parking fee in USD', 'DECIMAL'),
('motorcycle_multiplier', '1.0', 'Rate multiplier for motorcycles', 'DECIMAL'),
('car_multiplier', '2.0', 'Rate multiplier for cars', 'DECIMAL'),
('bus_multiplier', '4.0', 'Rate multiplier for buses', 'DECIMAL'),
('default_allocation_strategy', 'NEAREST', 'Default spot allocation strategy', 'STRING'),
('default_fee_strategy', 'HOURLY', 'Default fee calculation strategy', 'STRING');
```

## Indexes and Performance Optimization

### Composite Indexes for Common Queries

```sql
-- Find available spots by type and floor
CREATE INDEX idx_spot_availability 
ON parking_spot(status, spot_type, floor);

-- Find active parking sessions
CREATE INDEX idx_active_sessions 
ON parking_ticket(exit_time, license_plate) 
WHERE exit_time IS NULL;

-- Find unpaid tickets
CREATE INDEX idx_unpaid_tickets 
ON parking_ticket(is_paid, exit_time) 
WHERE is_paid = FALSE;
```

## Views for Common Queries

### 1. Available Spots Summary

```sql
CREATE VIEW available_spots_summary AS
SELECT 
    floor,
    COUNT(*) as total_spots,
    SUM(CASE WHEN status = 'AVAILABLE' THEN 1 ELSE 0 END) as available_spots,
    SUM(CASE WHEN status = 'OCCUPIED' THEN 1 ELSE 0 END) as occupied_spots,
    SUM(CASE WHEN status = 'RESERVED' THEN 1 ELSE 0 END) as reserved_spots,
    SUM(CASE WHEN status = 'MAINTENANCE' THEN 1 ELSE 0 END) as maintenance_spots,
    SUM(CASE WHEN spot_type = 'MOTORCYCLE_SPOT' AND status = 'AVAILABLE' THEN 1 ELSE 0 END) as available_motorcycle,
    SUM(CASE WHEN spot_type = 'CAR_SPOT' AND status = 'AVAILABLE' THEN 1 ELSE 0 END) as available_car,
    SUM(CASE WHEN spot_type = 'BUS_SPOT' AND status = 'AVAILABLE' THEN 1 ELSE 0 END) as available_bus
FROM parking_spot
GROUP BY floor;
```

### 2. Active Parking Sessions

```sql
CREATE VIEW active_parking_sessions AS
SELECT 
    t.ticket_id,
    t.license_plate,
    v.vehicle_type,
    v.owner_name,
    v.owner_phone,
    t.spot_id,
    s.floor,
    s.section,
    t.entry_time,
    TIMESTAMPDIFF(HOUR, t.entry_time, NOW()) as hours_parked,
    TIMESTAMPDIFF(MINUTE, t.entry_time, NOW()) as minutes_parked
FROM parking_ticket t
JOIN vehicle v ON t.license_plate = v.license_plate
JOIN parking_spot s ON t.spot_id = s.spot_id
WHERE t.exit_time IS NULL;
```

### 3. Revenue Summary

```sql
CREATE VIEW revenue_summary AS
SELECT 
    DATE(exit_time) as date,
    COUNT(*) as total_transactions,
    SUM(fee) as total_revenue,
    AVG(fee) as average_fee,
    SUM(CASE WHEN vehicle_type = 'MOTORCYCLE' THEN fee ELSE 0 END) as motorcycle_revenue,
    SUM(CASE WHEN vehicle_type = 'CAR' THEN fee ELSE 0 END) as car_revenue,
    SUM(CASE WHEN vehicle_type = 'BUS' THEN fee ELSE 0 END) as bus_revenue
FROM parking_ticket
WHERE exit_time IS NOT NULL AND is_paid = TRUE
GROUP BY DATE(exit_time);
```

## Triggers for Data Integrity

### 1. Update Floor Availability on Spot Status Change

```sql
DELIMITER //

CREATE TRIGGER update_floor_availability_after_spot_update
AFTER UPDATE ON parking_spot
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        -- Update floor statistics based on spot type
        IF NEW.spot_type = 'MOTORCYCLE_SPOT' THEN
            UPDATE parking_floor 
            SET available_motorcycle_spots = available_motorcycle_spots + 
                (CASE WHEN NEW.status = 'AVAILABLE' THEN 1 ELSE -1 END)
            WHERE floor_number = NEW.floor;
        ELSEIF NEW.spot_type = 'CAR_SPOT' THEN
            UPDATE parking_floor 
            SET available_car_spots = available_car_spots + 
                (CASE WHEN NEW.status = 'AVAILABLE' THEN 1 ELSE -1 END)
            WHERE floor_number = NEW.floor;
        ELSEIF NEW.spot_type = 'BUS_SPOT' THEN
            UPDATE parking_floor 
            SET available_bus_spots = available_bus_spots + 
                (CASE WHEN NEW.status = 'AVAILABLE' THEN 1 ELSE -1 END)
            WHERE floor_number = NEW.floor;
        END IF;
    END IF;
END//

DELIMITER ;
```

### 2. Log Parking Events

```sql
DELIMITER //

CREATE TRIGGER log_check_in
AFTER INSERT ON parking_ticket
FOR EACH ROW
BEGIN
    INSERT INTO parking_transaction_log (ticket_id, event_type, event_description, event_time)
    VALUES (NEW.ticket_id, 'CHECK_IN', 
            CONCAT('Vehicle ', NEW.license_plate, ' checked in at spot ', NEW.spot_id),
            NEW.entry_time);
END//

CREATE TRIGGER log_check_out
AFTER UPDATE ON parking_ticket
FOR EACH ROW
BEGIN
    IF OLD.exit_time IS NULL AND NEW.exit_time IS NOT NULL THEN
        INSERT INTO parking_transaction_log (ticket_id, event_type, event_description, event_time)
        VALUES (NEW.ticket_id, 'CHECK_OUT', 
                CONCAT('Vehicle ', NEW.license_plate, ' checked out. Fee: $', NEW.fee),
                NEW.exit_time);
    END IF;
END//

DELIMITER ;
```

## Stored Procedures

### 1. Check In Vehicle

```sql
DELIMITER //

CREATE PROCEDURE sp_check_in_vehicle(
    IN p_license_plate VARCHAR(20),
    IN p_vehicle_type VARCHAR(20),
    IN p_owner_name VARCHAR(100),
    IN p_owner_phone VARCHAR(20),
    OUT p_ticket_id VARCHAR(50),
    OUT p_spot_id VARCHAR(50)
)
BEGIN
    DECLARE v_spot_id VARCHAR(50);
    DECLARE v_ticket_id VARCHAR(50);
    
    -- Start transaction
    START TRANSACTION;
    
    -- Insert or update vehicle
    INSERT INTO vehicle (license_plate, vehicle_type, owner_name, owner_phone)
    VALUES (p_license_plate, p_vehicle_type, p_owner_name, p_owner_phone)
    ON DUPLICATE KEY UPDATE owner_name = p_owner_name, owner_phone = p_owner_phone;
    
    -- Find available spot
    SELECT spot_id INTO v_spot_id
    FROM parking_spot
    WHERE status = 'AVAILABLE' 
      AND spot_type = CONCAT(p_vehicle_type, '_SPOT')
    ORDER BY floor, section, spot_id
    LIMIT 1
    FOR UPDATE;
    
    IF v_spot_id IS NULL THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No available parking spot';
    END IF;
    
    -- Update spot status
    UPDATE parking_spot
    SET status = 'OCCUPIED', parked_vehicle_license = p_license_plate
    WHERE spot_id = v_spot_id;
    
    -- Generate ticket ID
    SET v_ticket_id = CONCAT('TKT-', LPAD(FLOOR(RAND() * 10000), 4, '0'));
    
    -- Create ticket
    INSERT INTO parking_ticket (ticket_id, license_plate, spot_id, vehicle_type, entry_time)
    VALUES (v_ticket_id, p_license_plate, v_spot_id, p_vehicle_type, NOW());
    
    -- Set output parameters
    SET p_ticket_id = v_ticket_id;
    SET p_spot_id = v_spot_id;
    
    COMMIT;
END//

DELIMITER ;
```

### 2. Check Out Vehicle

```sql
DELIMITER //

CREATE PROCEDURE sp_check_out_vehicle(
    IN p_ticket_id VARCHAR(50),
    OUT p_fee DECIMAL(10, 2)
)
BEGIN
    DECLARE v_spot_id VARCHAR(50);
    DECLARE v_entry_time TIMESTAMP;
    DECLARE v_vehicle_type VARCHAR(20);
    DECLARE v_hours BIGINT;
    DECLARE v_fee DECIMAL(10, 2);
    DECLARE v_base_rate DECIMAL(10, 2);
    DECLARE v_multiplier DECIMAL(10, 2);
    
    START TRANSACTION;
    
    -- Get ticket information
    SELECT spot_id, entry_time, vehicle_type
    INTO v_spot_id, v_entry_time, v_vehicle_type
    FROM parking_ticket
    WHERE ticket_id = p_ticket_id AND exit_time IS NULL
    FOR UPDATE;
    
    IF v_spot_id IS NULL THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Invalid or already processed ticket';
    END IF;
    
    -- Calculate parking duration in hours
    SET v_hours = TIMESTAMPDIFF(HOUR, v_entry_time, NOW());
    
    -- Get rate configuration
    SELECT CAST(config_value AS DECIMAL(10,2)) INTO v_base_rate
    FROM system_config WHERE config_key = 'hourly_base_rate';
    
    SELECT CAST(config_value AS DECIMAL(10,2)) INTO v_multiplier
    FROM system_config 
    WHERE config_key = CONCAT(LOWER(v_vehicle_type), '_multiplier');
    
    -- Calculate fee
    SET v_fee = v_hours * v_base_rate * v_multiplier;
    
    -- Apply minimum fee
    IF v_fee < 5.00 THEN
        SET v_fee = 5.00;
    END IF;
    
    -- Update ticket
    UPDATE parking_ticket
    SET exit_time = NOW(), fee = v_fee, is_paid = TRUE
    WHERE ticket_id = p_ticket_id;
    
    -- Free up spot
    UPDATE parking_spot
    SET status = 'AVAILABLE', parked_vehicle_license = NULL
    WHERE spot_id = v_spot_id;
    
    SET p_fee = v_fee;
    
    COMMIT;
END//

DELIMITER ;
```

## Migration from In-Memory to Database

### Steps:

1. **Create database and tables**
   ```sql
   CREATE DATABASE smart_parking_db;
   USE smart_parking_db;
   -- Run all CREATE TABLE statements
   ```

2. **Update Repository classes** to use JDBC/JPA instead of HashMap

3. **Add connection pooling** (HikariCP recommended)

4. **Implement transaction management** for critical operations

5. **Add database indexes** for performance optimization

---

**Note**: This schema is designed for MySQL/MariaDB but can be easily adapted for PostgreSQL or other RDBMS.
