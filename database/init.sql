-- =====================================================================
-- MediLink: Pharmacy & Supplier Restocking Platform
-- Schema + seed data. Runs automatically the first time the Docker
-- container starts with an empty volume.
-- Reset everything with:  docker compose down -v && docker compose up -d
-- =====================================================================

CREATE DATABASE IF NOT EXISTS medilink
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE medilink;

-- ---------------------------------------------------------------------
-- Ecosystem hierarchy: network -> enterprise -> organization -> user
-- ---------------------------------------------------------------------
CREATE TABLE network (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE enterprise (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    type        ENUM('PHARMACY','SUPPLIER') NOT NULL,
    network_id  INT NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_enterprise_name UNIQUE (name, network_id),
    CONSTRAINT fk_enterprise_network FOREIGN KEY (network_id)
        REFERENCES network(id) ON DELETE CASCADE
);

CREATE TABLE organization (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    type          ENUM('DISPENSARY','MANAGEMENT','ORDER_DESK','WAREHOUSE') NOT NULL,
    enterprise_id INT NOT NULL,
    CONSTRAINT uq_org_type UNIQUE (enterprise_id, type),
    CONSTRAINT fk_org_enterprise FOREIGN KEY (enterprise_id)
        REFERENCES enterprise(id) ON DELETE CASCADE
);

CREATE TABLE user_account (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password_hash   CHAR(64)     NOT NULL,           -- SHA-256 hex
    full_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(120),
    role            ENUM('SYSTEM_ADMIN','PHARMACY_ADMIN','SUPPLIER_ADMIN',
                         'PHARMACIST','WAREHOUSE_STAFF') NOT NULL,
    organization_id INT NULL,                         -- NULL only for SYSTEM_ADMIN
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_org FOREIGN KEY (organization_id)
        REFERENCES organization(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Business data
-- ---------------------------------------------------------------------
CREATE TABLE medicine (
    id                     INT AUTO_INCREMENT PRIMARY KEY,
    name                   VARCHAR(100) NOT NULL,
    category               VARCHAR(60)  NOT NULL,
    unit_price             DECIMAL(10,2) NOT NULL,
    description            VARCHAR(255),
    supplier_enterprise_id INT NOT NULL,
    CONSTRAINT uq_medicine UNIQUE (name, supplier_enterprise_id),
    CONSTRAINT chk_medicine_price CHECK (unit_price >= 0),
    CONSTRAINT fk_medicine_supplier FOREIGN KEY (supplier_enterprise_id)
        REFERENCES enterprise(id) ON DELETE CASCADE
);

CREATE TABLE pharmacy_stock (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    enterprise_id INT NOT NULL,
    medicine_id   INT NOT NULL,
    quantity      INT NOT NULL DEFAULT 0,
    reorder_level INT NOT NULL DEFAULT 20,
    CONSTRAINT uq_pharmacy_stock UNIQUE (enterprise_id, medicine_id),
    CONSTRAINT chk_pharmacy_qty CHECK (quantity >= 0 AND reorder_level >= 0),
    CONSTRAINT fk_pstock_enterprise FOREIGN KEY (enterprise_id)
        REFERENCES enterprise(id) ON DELETE CASCADE,
    CONSTRAINT fk_pstock_medicine FOREIGN KEY (medicine_id)
        REFERENCES medicine(id) ON DELETE CASCADE
);

CREATE TABLE warehouse_stock (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    enterprise_id INT NOT NULL,
    medicine_id   INT NOT NULL,
    quantity      INT NOT NULL DEFAULT 0,
    reorder_level INT NOT NULL DEFAULT 100,
    CONSTRAINT uq_warehouse_stock UNIQUE (enterprise_id, medicine_id),
    CONSTRAINT chk_warehouse_qty CHECK (quantity >= 0 AND reorder_level >= 0),
    CONSTRAINT fk_wstock_enterprise FOREIGN KEY (enterprise_id)
        REFERENCES enterprise(id) ON DELETE CASCADE,
    CONSTRAINT fk_wstock_medicine FOREIGN KEY (medicine_id)
        REFERENCES medicine(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Work requests: one table, the `type` column tells which subclass.
-- parent_request_id links the steps of one order into a chain.
-- ---------------------------------------------------------------------
CREATE TABLE work_request (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    type              ENUM('PURCHASE_APPROVAL','RESTOCK_ORDER',
                           'FULFILLMENT','DELIVERY_CONFIRMATION') NOT NULL,
    status            ENUM('PENDING','APPROVED','REJECTED',
                           'IN_PROGRESS','SHIPPED','COMPLETED') NOT NULL DEFAULT 'PENDING',
    sender_id         INT NULL,
    receiver_org_id   INT NOT NULL,
    resolver_id       INT NULL,
    medicine_id       INT NOT NULL,
    quantity          INT NOT NULL,
    message           VARCHAR(255),
    resolution_note   VARCHAR(255),
    parent_request_id INT NULL,
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                      ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_wr_qty CHECK (quantity > 0),
    CONSTRAINT fk_wr_sender   FOREIGN KEY (sender_id)       REFERENCES user_account(id) ON DELETE SET NULL,
    CONSTRAINT fk_wr_resolver FOREIGN KEY (resolver_id)     REFERENCES user_account(id) ON DELETE SET NULL,
    CONSTRAINT fk_wr_receiver FOREIGN KEY (receiver_org_id) REFERENCES organization(id) ON DELETE CASCADE,
    CONSTRAINT fk_wr_medicine FOREIGN KEY (medicine_id)     REFERENCES medicine(id)     ON DELETE RESTRICT,
    CONSTRAINT fk_wr_parent   FOREIGN KEY (parent_request_id) REFERENCES work_request(id) ON DELETE SET NULL,
    INDEX idx_wr_receiver_status (receiver_org_id, status)
);

-- =====================================================================
-- SEED DATA  (every account's password is:  Pass@123)
-- =====================================================================
INSERT INTO network (name) VALUES ('Toronto Health Network');

INSERT INTO enterprise (name, type, network_id) VALUES
 ('CityCare Pharmacy',      'PHARMACY', 1),
 ('MedSupply Distributors', 'SUPPLIER', 1);

INSERT INTO organization (name, type, enterprise_id) VALUES
 ('CityCare Dispensary',  'DISPENSARY', 1),
 ('CityCare Management',  'MANAGEMENT', 1),
 ('MedSupply Order Desk', 'ORDER_DESK', 2),
 ('MedSupply Warehouse',  'WAREHOUSE',  2);

INSERT INTO user_account (username, password_hash, full_name, email, role, organization_id) VALUES
 ('sysadmin',   SHA2('Pass@123', 256), 'Sam System',     'sysadmin@medilink.ca',  'SYSTEM_ADMIN',    NULL),
 ('pharmadmin', SHA2('Pass@123', 256), 'Priya Patel',    'priya@citycare.ca',     'PHARMACY_ADMIN',  2),
 ('supadmin',   SHA2('Pass@123', 256), 'Marcus Chen',    'marcus@medsupply.ca',   'SUPPLIER_ADMIN',  3),
 ('pharmacist', SHA2('Pass@123', 256), 'Olivia Brown',   'olivia@citycare.ca',    'PHARMACIST',      1),
 ('warehouse',  SHA2('Pass@123', 256), 'Daniel Okafor',  'daniel@medsupply.ca',   'WAREHOUSE_STAFF', 4);

INSERT INTO medicine (name, category, unit_price, description, supplier_enterprise_id) VALUES
 ('Amoxicillin 500mg',      'Antibiotic',     0.45, 'Capsule, broad-spectrum antibiotic', 2),
 ('Ibuprofen 200mg',        'Pain Relief',    0.12, 'Tablet, anti-inflammatory',          2),
 ('Paracetamol 500mg',      'Pain Relief',    0.08, 'Tablet, fever and pain',             2),
 ('Metformin 500mg',        'Diabetes',       0.20, 'Tablet, type 2 diabetes',            2),
 ('Atorvastatin 20mg',      'Cardiovascular', 0.35, 'Tablet, cholesterol',                2),
 ('Lisinopril 10mg',        'Cardiovascular', 0.25, 'Tablet, blood pressure',             2),
 ('Salbutamol Inhaler',     'Respiratory',    8.50, '100mcg metered-dose inhaler',        2),
 ('Cetirizine 10mg',        'Allergy',        0.10, 'Tablet, antihistamine',              2),
 ('Omeprazole 20mg',        'Gastro',         0.30, 'Capsule, acid reflux',               2),
 ('Insulin Glargine Pen',   'Diabetes',      25.00, 'Long-acting insulin, 3mL pen',       2);

INSERT INTO warehouse_stock (enterprise_id, medicine_id, quantity, reorder_level) VALUES
 (2, 1, 5000, 500), (2, 2, 8000, 500), (2, 3, 9000, 500), (2, 4, 4000, 400),
 (2, 5, 3000, 300), (2, 6, 3500, 300), (2, 7,  600, 100), (2, 8, 7000, 500),
 (2, 9, 4500, 400), (2,10,  300,  50);

-- A few rows are deliberately below reorder level so the demo has low-stock alerts
INSERT INTO pharmacy_stock (enterprise_id, medicine_id, quantity, reorder_level) VALUES
 (1, 1,  15,  50), (1, 2, 240,  60), (1, 3, 300,  80), (1, 4,  90,  40),
 (1, 5,  25,  30), (1, 6, 120,  40), (1, 7,   4,  10), (1, 8, 180,  50),
 (1, 9,  70,  30), (1,10,  12,   5);

-- One open request so the Pharmacy Admin inbox is not empty on first login
INSERT INTO work_request (type, status, sender_id, receiver_org_id, medicine_id, quantity, message) VALUES
 ('PURCHASE_APPROVAL', 'PENDING', 4, 2, 1, 200, 'Amoxicillin is below reorder level (15 left).');
