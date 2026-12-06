-- =====================================================================
-- Courier Management System - MySQL Database Schema
-- =====================================================================
-- This script is provided for reference / manual setup.
-- The Spring Boot application will auto-create/update these tables via
-- Hibernate (spring.jpa.hibernate.ddl-auto=update) on first run, so running
-- this script manually is OPTIONAL.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS courier_management_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE courier_management_db;

-- ---------------------------------------------------------------------
-- USERS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(15),
    role ENUM('ADMIN','CUSTOMER','AGENT') NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME,
    updated_at DATETIME
);

-- ---------------------------------------------------------------------
-- CUSTOMERS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    default_address VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    pincode VARCHAR(10),
    registration_message VARCHAR(500),
    created_at DATETIME,
    CONSTRAINT fk_customers_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- DELIVERY AGENTS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS delivery_agents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    vehicle_number VARCHAR(20),
    service_area VARCHAR(100),
    availability ENUM('AVAILABLE','BUSY','OFFLINE') NOT NULL DEFAULT 'AVAILABLE',
    registration_message VARCHAR(500),
    created_at DATETIME,
    CONSTRAINT fk_agents_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- ADDRESSES (saved customer addresses)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    type ENUM('HOME','OFFICE','OTHER') NOT NULL DEFAULT 'HOME',
    CONSTRAINT fk_addresses_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- COURIERS (also represents a "Booking" - the shipment request)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS couriers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tracking_number VARCHAR(20) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    agent_id BIGINT,
    pickup_agent_id BIGINT,

    sender_name VARCHAR(100) NOT NULL,
    sender_phone VARCHAR(15) NOT NULL,
    pickup_address VARCHAR(255) NOT NULL,
    pickup_city VARCHAR(100) NOT NULL,
    pickup_pincode VARCHAR(10) NOT NULL,

    receiver_name VARCHAR(100) NOT NULL,
    receiver_phone VARCHAR(15) NOT NULL,
    delivery_address VARCHAR(255) NOT NULL,
    delivery_city VARCHAR(100) NOT NULL,
    delivery_pincode VARCHAR(10) NOT NULL,

    parcel_description VARCHAR(255),
    parcel_image LONGTEXT,
    product_type ENUM('DOCUMENTS','CLOTHING','ELECTRONICS','FOOD','FRAGILE_GLASSWARE','OTHER'),
    weight_kg DOUBLE NOT NULL,
    fragile BOOLEAN NOT NULL DEFAULT FALSE,
    delivery_type ENUM('STANDARD','EXPRESS','SAME_DAY') DEFAULT 'STANDARD',
    shipping_cost DECIMAL(10,2) NOT NULL,
    status ENUM('BOOKED','APPROVED','PACKED','OUT_FOR_DELIVERY','AWAITING_ADMIN_CONFIRMATION','DELIVERED','CANCELLED','FAILED','ON_HOLD') NOT NULL DEFAULT 'BOOKED',
    delivery_notes VARCHAR(500),

    expected_delivery_date DATETIME,
    created_at DATETIME,
    updated_at DATETIME,

    CONSTRAINT fk_couriers_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_couriers_agent FOREIGN KEY (agent_id) REFERENCES delivery_agents(id),
    CONSTRAINT fk_couriers_pickup_agent FOREIGN KEY (pickup_agent_id) REFERENCES delivery_agents(id)
);

-- ---------------------------------------------------------------------
-- TRACKING HISTORY
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tracking_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    courier_id BIGINT NOT NULL,
    status ENUM('BOOKED','APPROVED','PACKED','OUT_FOR_DELIVERY','AWAITING_ADMIN_CONFIRMATION','DELIVERED','CANCELLED','FAILED','ON_HOLD') NOT NULL,
    location VARCHAR(150),
    remarks VARCHAR(500),
    updated_by VARCHAR(100),
    created_at DATETIME,
    CONSTRAINT fk_tracking_courier FOREIGN KEY (courier_id) REFERENCES couriers(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- PAYMENTS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    courier_id BIGINT NOT NULL UNIQUE,
    amount DECIMAL(10,2) NOT NULL,
    method ENUM('CASH_ON_DELIVERY','CARD','UPI','WALLET') NOT NULL,
    status ENUM('PENDING','PAID','FAILED','REFUNDED') NOT NULL DEFAULT 'PENDING',
    transaction_ref VARCHAR(100),
    paid_at DATETIME,
    created_at DATETIME,
    CONSTRAINT fk_payments_courier FOREIGN KEY (courier_id) REFERENCES couriers(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- INVOICES
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    courier_id BIGINT NOT NULL UNIQUE,
    invoice_number VARCHAR(30) NOT NULL UNIQUE,
    amount DECIMAL(10,2) NOT NULL,
    generated_at DATETIME,
    CONSTRAINT fk_invoices_courier FOREIGN KEY (courier_id) REFERENCES couriers(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- NOTIFICATIONS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    message VARCHAR(255) NOT NULL,
    type VARCHAR(30),
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- ISSUE REPORTS (raised by Delivery Persons, reviewed by Admin)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS issue_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    courier_id BIGINT NOT NULL,
    agent_id BIGINT NOT NULL,
    issue_type ENUM('WRONG_WEIGHT','INCORRECT_PACKAGE','DAMAGED_PACKAGE','WRONG_ADDRESS','OTHER') NOT NULL,
    description VARCHAR(500),
    status ENUM('REPORTED','CUSTOMER_NOTIFIED','RESOLVED','REJECTED') NOT NULL DEFAULT 'REPORTED',
    created_at DATETIME,
    CONSTRAINT fk_issue_reports_courier FOREIGN KEY (courier_id) REFERENCES couriers(id) ON DELETE CASCADE,
    CONSTRAINT fk_issue_reports_agent FOREIGN KEY (agent_id) REFERENCES delivery_agents(id)
);

-- ---------------------------------------------------------------------
-- Indexes for frequently searched columns
-- ---------------------------------------------------------------------
CREATE INDEX idx_couriers_status ON couriers(status);
CREATE INDEX idx_couriers_tracking_number ON couriers(tracking_number);
CREATE INDEX idx_tracking_history_courier ON tracking_history(courier_id);

-- =====================================================================
-- MIGRATING AN EXISTING DATABASE (already has data)
-- =====================================================================
-- Hibernate's ddl-auto=update will add new TABLES and COLUMNS automatically,
-- but it will NOT widen existing MySQL ENUM columns when new enum constants
-- are added on the Java side. If you're upgrading an existing database
-- (rather than starting fresh) and see an error like:
--   "Data truncated for column 'status'"
-- run the statements below manually:
--
-- ALTER TABLE couriers
--   MODIFY COLUMN status ENUM('BOOKED','APPROVED','PACKED','OUT_FOR_DELIVERY','AWAITING_ADMIN_CONFIRMATION','DELIVERED','CANCELLED','FAILED','ON_HOLD') NOT NULL DEFAULT 'BOOKED';
--
-- ALTER TABLE tracking_history
--   MODIFY COLUMN status ENUM('BOOKED','APPROVED','PACKED','OUT_FOR_DELIVERY','AWAITING_ADMIN_CONFIRMATION','DELIVERED','CANCELLED','FAILED','ON_HOLD') NOT NULL;
--
-- ALTER TABLE issue_reports
--   MODIFY COLUMN status ENUM('REPORTED','CUSTOMER_NOTIFIED','RESOLVED','REJECTED') NOT NULL DEFAULT 'REPORTED';
--
-- ALTER TABLE couriers
--   MODIFY COLUMN delivery_type ENUM('STANDARD','EXPRESS','SAME_DAY') DEFAULT 'STANDARD';
