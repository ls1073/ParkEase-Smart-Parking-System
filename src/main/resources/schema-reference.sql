-- ==================================================================
-- ParkEase - Smart Parking Management System
-- PostgreSQL Schema Reference
--
-- This schema is generated automatically by Hibernate at runtime
-- (spring.jpa.hibernate.ddl-auto=update). This file is provided as a
-- reference / for manual provisioning in environments where automatic
-- DDL generation is disabled.
-- ==================================================================

CREATE DATABASE parkease_db;

-- \c parkease_db;

-- ==================================================================
-- Table: users
-- ==================================================================
CREATE TABLE IF NOT EXISTS users (
    id              BIGSERIAL PRIMARY KEY,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    email           VARCHAR(100) NOT NULL,
    phone           VARCHAR(15),
    password        VARCHAR(255) NOT NULL,
    role            VARCHAR(20)  NOT NULL,
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users (email);

-- ==================================================================
-- Table: vehicles
-- ==================================================================
CREATE TABLE IF NOT EXISTS vehicles (
    id              BIGSERIAL PRIMARY KEY,
    vehicle_number  VARCHAR(20) NOT NULL,
    vehicle_type    VARCHAR(20) NOT NULL,
    brand           VARCHAR(50),
    model           VARCHAR(50),
    color           VARCHAR(30),
    user_id         BIGINT      NOT NULL,
    CONSTRAINT uk_vehicles_vehicle_number UNIQUE (vehicle_number),
    CONSTRAINT fk_vehicles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_vehicles_vehicle_number ON vehicles (vehicle_number);

-- ==================================================================
-- Table: parking_slots
-- ==================================================================
CREATE TABLE IF NOT EXISTS parking_slots (
    id              BIGSERIAL PRIMARY KEY,
    slot_number     VARCHAR(20) NOT NULL,
    floor           INTEGER     NOT NULL,
    zone            VARCHAR(20),
    slot_type       VARCHAR(20) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    CONSTRAINT uk_slots_slot_number UNIQUE (slot_number)
);

CREATE INDEX IF NOT EXISTS idx_slots_status ON parking_slots (status);
CREATE INDEX IF NOT EXISTS idx_slots_slot_type ON parking_slots (slot_type);

-- ==================================================================
-- Table: bookings
-- ==================================================================
CREATE TABLE IF NOT EXISTS bookings (
    id              BIGSERIAL PRIMARY KEY,
    booking_time    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    entry_time      TIMESTAMP,
    exit_time       TIMESTAMP,
    total_amount    NUMERIC(10,2),
    status          VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    user_id         BIGINT         NOT NULL,
    vehicle_id      BIGINT         NOT NULL,
    slot_id         BIGINT         NOT NULL,
    CONSTRAINT fk_bookings_user    FOREIGN KEY (user_id)    REFERENCES users (id)          ON DELETE CASCADE,
    CONSTRAINT fk_bookings_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id)        ON DELETE CASCADE,
    CONSTRAINT fk_bookings_slot    FOREIGN KEY (slot_id)    REFERENCES parking_slots (id)   ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_bookings_status ON bookings (status);
CREATE INDEX IF NOT EXISTS idx_bookings_user ON bookings (user_id);
