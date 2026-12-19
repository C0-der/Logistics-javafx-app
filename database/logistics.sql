-- MySQL 8+ schema for the Logistics JavaFX application.
-- Run this file with a MySQL account that can create databases, tables, routines, and triggers.

CREATE DATABASE IF NOT EXISTS logistics_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE logistics_db;

-- Legacy plain-text passwords are upgraded to PBKDF2 hashes after successful login.
-- Provision only local/test credentials until an in-app user administration workflow is available.
CREATE TABLE IF NOT EXISTS users (
    user_id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(80) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'user',
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_username (username)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Person (
    person_id INT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(160) NOT NULL,
    address VARCHAR(500) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    date_of_birth DATE NOT NULL,
    PRIMARY KEY (person_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS FullTimeDriver (
    person_id INT NOT NULL,
    employee_number VARCHAR(50) NOT NULL,
    salary DECIMAL(12, 2) NOT NULL,
    hire_date DATE NOT NULL,
    PRIMARY KEY (person_id),
    UNIQUE KEY uq_full_time_driver_employee_number (employee_number),
    CONSTRAINT chk_full_time_driver_salary CHECK (salary > 0),
    CONSTRAINT fk_full_time_driver_person FOREIGN KEY (person_id)
        REFERENCES Person (person_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ContractDriver (
    person_id INT NOT NULL,
    contract_number VARCHAR(50) NOT NULL,
    hourly_rate DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (person_id),
    UNIQUE KEY uq_contract_driver_number (contract_number),
    CONSTRAINT chk_contract_driver_hourly_rate CHECK (hourly_rate > 0),
    CONSTRAINT fk_contract_driver_person FOREIGN KEY (person_id)
        REFERENCES Person (person_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Depot (
    depot_id INT NOT NULL AUTO_INCREMENT,
    depot_name VARCHAR(120) NOT NULL,
    location VARCHAR(255) NOT NULL,
    PRIMARY KEY (depot_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Vehicle (
    vehicle_id INT NOT NULL AUTO_INCREMENT,
    registration_number VARCHAR(32) NOT NULL,
    vehicle_type VARCHAR(80) NOT NULL,
    capacity INT NOT NULL,
    purchase_date DATE NOT NULL,
    depot_id INT NULL,
    PRIMARY KEY (vehicle_id),
    UNIQUE KEY uq_vehicle_registration_number (registration_number),
    KEY ix_vehicle_depot_id (depot_id),
    CONSTRAINT chk_vehicle_capacity CHECK (capacity > 0),
    CONSTRAINT fk_vehicle_depot FOREIGN KEY (depot_id)
        REFERENCES Depot (depot_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Client (
    client_id INT NOT NULL AUTO_INCREMENT,
    client_name VARCHAR(160) NOT NULL,
    PRIMARY KEY (client_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Delivery (
    delivery_id INT NOT NULL AUTO_INCREMENT,
    origin VARCHAR(255) NOT NULL,
    destination VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    delivery_status ENUM('Scheduled', 'In Transit', 'Delayed', 'Completed', 'Cancelled')
        NOT NULL DEFAULT 'Scheduled',
    delivery_date DATE NOT NULL,
    client_id INT NULL,
    vehicle_id INT NULL,
    PRIMARY KEY (delivery_id),
    KEY ix_delivery_date (delivery_date),
    KEY ix_delivery_status (delivery_status),
    KEY ix_delivery_client_id (client_id),
    KEY ix_delivery_vehicle_id (vehicle_id),
    CONSTRAINT fk_delivery_client FOREIGN KEY (client_id)
        REFERENCES Client (client_id) ON DELETE SET NULL,
    CONSTRAINT fk_delivery_vehicle FOREIGN KEY (vehicle_id)
        REFERENCES Vehicle (vehicle_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Maintenance (
    maintenance_id INT NOT NULL AUTO_INCREMENT,
    vehicle_id INT NOT NULL,
    maintenance_type VARCHAR(100) NOT NULL,
    maintenance_date DATE NOT NULL,
    cost DECIMAL(12, 2) NOT NULL,
    PRIMARY KEY (maintenance_id),
    KEY ix_maintenance_date (maintenance_date),
    CONSTRAINT chk_maintenance_cost CHECK (cost > 0),
    CONSTRAINT fk_maintenance_vehicle FOREIGN KEY (vehicle_id)
        REFERENCES Vehicle (vehicle_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Driver_Assignment (
    assignment_id INT NOT NULL AUTO_INCREMENT,
    person_id INT NOT NULL,
    delivery_id INT NOT NULL,
    role VARCHAR(32) NOT NULL,
    hours_worked DECIMAL(8, 2) NOT NULL,
    PRIMARY KEY (assignment_id),
    UNIQUE KEY uq_driver_assignment (person_id, delivery_id),
    KEY ix_driver_assignment_delivery (delivery_id),
    CONSTRAINT chk_driver_assignment_role CHECK (role IN ('main driver', 'assistant')),
    CONSTRAINT chk_driver_assignment_hours CHECK (hours_worked > 0),
    CONSTRAINT fk_driver_assignment_person FOREIGN KEY (person_id)
        REFERENCES Person (person_id) ON DELETE CASCADE,
    CONSTRAINT fk_driver_assignment_delivery FOREIGN KEY (delivery_id)
        REFERENCES Delivery (delivery_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Report (
    report_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(160) NOT NULL,
    date DATE NOT NULL,
    description TEXT NOT NULL,
    PRIMARY KEY (report_id),
    KEY ix_report_date (date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS delivery_log (
    Log_id INT NOT NULL AUTO_INCREMENT,
    delivery_id INT NULL,
    log_date DATE NOT NULL,
    description VARCHAR(500) NOT NULL,
    PRIMARY KEY (Log_id),
    KEY ix_delivery_log_date (log_date),
    CONSTRAINT fk_delivery_log_delivery FOREIGN KEY (delivery_id)
        REFERENCES Delivery (delivery_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW Active_Deliveries_View AS
SELECT
    d.delivery_id,
    d.delivery_date,
    c.client_name,
    v.registration_number,
    d.delivery_status
FROM Delivery d
LEFT JOIN Client c ON c.client_id = d.client_id
LEFT JOIN Vehicle v ON v.vehicle_id = d.vehicle_id
WHERE d.delivery_status IN ('Scheduled', 'In Transit', 'Delayed');

CREATE OR REPLACE VIEW Driver_Workload_View AS
SELECT
    p.person_id,
    p.full_name AS driver_name,
    COUNT(da.assignment_id) AS number_of_deliveries,
    COALESCE(SUM(da.hours_worked), 0) AS total_hours_worked
FROM Person p
LEFT JOIN Driver_Assignment da ON da.person_id = p.person_id
WHERE EXISTS (SELECT 1 FROM FullTimeDriver ftd WHERE ftd.person_id = p.person_id)
   OR EXISTS (SELECT 1 FROM ContractDriver cd WHERE cd.person_id = p.person_id)
GROUP BY p.person_id, p.full_name;

DELIMITER $$

CREATE PROCEDURE assign_driver_to_delivery(
    IN p_person_id INT,
    IN p_delivery_id INT,
    IN p_role VARCHAR(32),
    IN p_hours_worked DECIMAL(8, 2)
)
BEGIN
    IF p_hours_worked <= 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'hours worked must be greater than 0';
    END IF;

    INSERT INTO Driver_Assignment (person_id, delivery_id, role, hours_worked)
    VALUES (p_person_id, p_delivery_id, p_role, p_hours_worked);
END$$

CREATE PROCEDURE record_vehicle_maintenance(
    IN p_vehicle_id INT,
    IN p_maintenance_date DATE,
    IN p_maintenance_type VARCHAR(100),
    IN p_cost DECIMAL(12, 2)
)
BEGIN
    IF p_cost <= 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'maintenance cost must be greater than 0';
    END IF;

    INSERT INTO Maintenance (vehicle_id, maintenance_date, maintenance_type, cost)
    VALUES (p_vehicle_id, p_maintenance_date, p_maintenance_type, p_cost);
END$$

CREATE FUNCTION total_deliveries_by_driver(p_person_id INT)
RETURNS INT
READS SQL DATA
BEGIN
    DECLARE delivery_count INT;

    SELECT COUNT(*)
    INTO delivery_count
    FROM Driver_Assignment
    WHERE person_id = p_person_id;

    RETURN delivery_count;
END$$

CREATE FUNCTION vehicle_total_maintenance(p_vehicle_id INT)
RETURNS DECIMAL(12, 2)
READS SQL DATA
BEGIN
    DECLARE total_cost DECIMAL(12, 2);

    SELECT COALESCE(SUM(cost), 0)
    INTO total_cost
    FROM Maintenance
    WHERE vehicle_id = p_vehicle_id;

    RETURN total_cost;
END$$

CREATE TRIGGER delivery_after_insert
AFTER INSERT ON Delivery
FOR EACH ROW
BEGIN
    INSERT INTO delivery_log (delivery_id, log_date, description)
    VALUES (NEW.delivery_id, CURRENT_DATE, 'Delivery created');
END$$

CREATE TRIGGER delivery_after_status_update
AFTER UPDATE ON Delivery
FOR EACH ROW
BEGIN
    IF OLD.delivery_status <> NEW.delivery_status THEN
        INSERT INTO delivery_log (delivery_id, log_date, description)
        VALUES (
            NEW.delivery_id,
            CURRENT_DATE,
            CONCAT('Status changed from ', OLD.delivery_status, ' to ', NEW.delivery_status)
        );
    END IF;
END$$

DELIMITER ;

-- Create a dedicated MySQL account locally and grant it access to logistics_db.
-- Set the same account name and password in .env; do not use a root account in the app.
-- Example (replace the password before running):
-- CREATE USER 'logistics_admin'@'localhost' IDENTIFIED BY 'replace-with-a-local-password';
-- GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE, SHOW VIEW ON logistics_db.* TO 'logistics_admin'@'localhost';
--
-- The app has no user-registration screen. For local testing, add a dummy login:
-- INSERT INTO users (username, password, role) VALUES ('admin', 'replace-with-a-local-password', 'admin');
