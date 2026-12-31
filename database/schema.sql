-- Grama Niladhari Management System: tables used by the application.
-- Written from the application code. Existing tables are left unchanged (IF NOT EXISTS).
-- Import:  mysql -u root -p < database/schema.sql

CREATE DATABASE IF NOT EXISTS GNMS CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE GNMS;

CREATE TABLE IF NOT EXISTS users (
    user_id  INT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL COMMENT 'PBKDF2 hash, never plain text',
    fullname VARCHAR(150) NOT NULL,
    email    VARCHAR(150) NOT NULL,
    role     ENUM('admin', 'gn_officer', 'clerk') NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS gn (
    gn_id        INT PRIMARY KEY,
    gn_code      VARCHAR(30)  NOT NULL UNIQUE,
    gn_name      VARCHAR(150) NOT NULL,
    district     VARCHAR(100),
    created_by   INT NOT NULL,
    created_date DATE NOT NULL,
    user_id      INT NOT NULL,
    FOREIGN KEY (created_by) REFERENCES users (user_id),
    FOREIGN KEY (user_id)    REFERENCES users (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clerk (
    clerk_id       INT PRIMARY KEY,
    clerk_name     VARCHAR(150) NOT NULL,
    user_id        INT NOT NULL,
    assigned_gn_id INT,
    created_by     INT NOT NULL,
    created_date   DATE NOT NULL,
    FOREIGN KEY (user_id)        REFERENCES users (user_id),
    FOREIGN KEY (assigned_gn_id) REFERENCES gn (gn_id),
    FOREIGN KEY (created_by)     REFERENCES users (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS citizens (
    citizen_id     INT PRIMARY KEY,
    nic            VARCHAR(12)  NOT NULL UNIQUE,
    fullname       VARCHAR(150) NOT NULL,
    address        VARCHAR(255) NOT NULL,
    phone          VARCHAR(10),
    email          VARCHAR(150),
    dob            DATE NOT NULL,
    gender         ENUM('Male', 'Female', 'Others') NOT NULL,
    maritalstatus  ENUM('Single', 'Married', 'Divorced', 'Widowed') NOT NULL,
    occupation     VARCHAR(100) NOT NULL,
    family_head_id INT COMMENT 'citizen_id of the head of the family',
    create_by      INT NOT NULL,
    create_date    DATE NOT NULL,
    FOREIGN KEY (family_head_id) REFERENCES citizens (citizen_id),
    FOREIGN KEY (create_by)      REFERENCES users (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS families (
    family_id      INT PRIMARY KEY,
    family_head_id INT NOT NULL,
    address        VARCHAR(255) NOT NULL,
    total_members  INT NOT NULL,
    monthly_income DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (family_head_id) REFERENCES citizens (citizen_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS certificate (
    certificate_id     INT PRIMARY KEY,
    citizen_id         INT NOT NULL,
    certificate_type   ENUM('residence', 'character', 'income', 'birth', 'marriage', 'death') NOT NULL,
    issue_date         DATE NOT NULL,
    purpose            VARCHAR(255) NOT NULL,
    certificate_number VARCHAR(50) NOT NULL UNIQUE,
    validity_period    DATE,
    status             ENUM('active', 'expired', 'cancelled') NOT NULL,
    FOREIGN KEY (citizen_id) REFERENCES citizens (citizen_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS welfare (
    service_id        INT PRIMARY KEY,
    citizen_id        INT NOT NULL,
    service_type      ENUM('samurdhi', 'elderly_allowance', 'disability_allowance', 'scholarship', 'other') NOT NULL,
    amount            DECIMAL(12, 2),
    distribution_date DATE NOT NULL,
    status            ENUM('pending', 'approved', 'distributed', 'cancelled') NOT NULL,
    notes             TEXT,
    FOREIGN KEY (citizen_id) REFERENCES citizens (citizen_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS incidents (
    incident_id    INT PRIMARY KEY,
    incident_type  ENUM('theft', 'assault', 'domestic_violence', 'property_dispute', 'other') NOT NULL,
    incident_date  DATE NOT NULL,
    location       VARCHAR(255) NOT NULL,
    description    TEXT NOT NULL,
    complainant_id INT NOT NULL,
    accused_id     INT NOT NULL,
    status         ENUM('reported', 'investigating', 'resolved', 'closed') NOT NULL,
    FOREIGN KEY (complainant_id) REFERENCES citizens (citizen_id),
    FOREIGN KEY (accused_id)     REFERENCES citizens (citizen_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS land_property (
    property_id       INT PRIMARY KEY,
    owner_id          INT NOT NULL,
    property_type     ENUM('residential', 'commercial', 'agricultural', 'vacant') NOT NULL,
    address           VARCHAR(255) NOT NULL,
    extent            VARCHAR(100),
    deed_number       VARCHAR(100),
    registration_date DATE NOT NULL,
    current_value     DECIMAL(15, 2) NOT NULL,
    status            ENUM('legal', 'disputed', 'illegal_use') NOT NULL,
    notes             TEXT,
    FOREIGN KEY (owner_id) REFERENCES citizens (citizen_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS disasters (
    disaster_id       INT PRIMARY KEY,
    disaster_type     ENUM('flood', 'drought', 'landslide', 'cyclone', 'fire', 'other') NOT NULL,
    occurrence_date   DATE NOT NULL,
    location          VARCHAR(255) NOT NULL,
    severity          ENUM('low', 'medium', 'high', 'critical') NOT NULL,
    affected_families INT,
    damage_estimate   DECIMAL(15, 2),
    relief_provided   TEXT,
    status            ENUM('ongoing', 'resolved', 'monitoring') NOT NULL,
    created_by        INT NOT NULL,
    created_date      DATE NOT NULL,
    FOREIGN KEY (created_by) REFERENCES users (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS community_activities (
    activity_id        INT PRIMARY KEY,
    activity_name      VARCHAR(150) NOT NULL,
    activity_type      ENUM('meeting', 'training', 'ngo_program', 'development_project', 'other') NOT NULL,
    organizer          VARCHAR(150),
    activity_date      DATE NOT NULL,
    location           VARCHAR(255) NOT NULL,
    participants_count INT NOT NULL,
    description        TEXT,
    outcomes           TEXT,
    status             ENUM('planned', 'ongoing', 'completed', 'cancelled') NOT NULL,
    created_by         INT NOT NULL,
    created_date       DATE NOT NULL,
    FOREIGN KEY (created_by) REFERENCES users (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS voter (
    voter_id           INT PRIMARY KEY,
    citizen_nic        VARCHAR(12) NOT NULL UNIQUE,
    electoral_district VARCHAR(100) NOT NULL,
    registration_date  DATE NOT NULL,
    status             ENUM('Active', 'Inactive', 'Deceased', 'Transferred') NOT NULL,
    FOREIGN KEY (citizen_nic) REFERENCES citizens (nic) ON UPDATE CASCADE
) ENGINE=InnoDB;
