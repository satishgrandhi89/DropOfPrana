CREATE DATABASE IF NOT EXISTS blood_donor_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE blood_donor_management;
CREATE TABLE IF NOT EXISTS donors (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 full_name VARCHAR(120) NULL, dob DATE NULL, gender VARCHAR(30) NULL,
 blood_group ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NULL,
 mobile VARCHAR(20) NOT NULL, alternate_mobile VARCHAR(20), email VARCHAR(160) NOT NULL,
 address VARCHAR(250) NULL, city VARCHAR(80) NULL, district VARCHAR(80) NULL,
 state VARCHAR(80) NULL, pin VARCHAR(10) NULL, weight DECIMAL(5,1),
 previous_donation BOOLEAN NOT NULL DEFAULT FALSE, last_donation DATE,
 available BOOLEAN NOT NULL DEFAULT TRUE, emergency BOOLEAN NOT NULL DEFAULT FALSE,
 username VARCHAR(60) NOT NULL UNIQUE, password_hash VARCHAR(250) NOT NULL,
 contact_consent BOOLEAN NOT NULL DEFAULT FALSE, terms_consent BOOLEAN NOT NULL DEFAULT FALSE,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 registered BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 UNIQUE KEY uq_donor_email (email),
 UNIQUE KEY uq_donor_mobile (mobile),
 INDEX matching_idx (blood_group, city, available, active, registered)
);
CREATE TABLE IF NOT EXISTS blood_requests (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, requester_name VARCHAR(120) NOT NULL,
 contact VARCHAR(20) NOT NULL, blood_group ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NOT NULL,
 units INT UNSIGNED NOT NULL, hospital VARCHAR(160) NOT NULL, city VARCHAR(80) NOT NULL,
 district VARCHAR(80) NOT NULL, state VARCHAR(80) NOT NULL, pin VARCHAR(10) NOT NULL,
 needed_date DATE NOT NULL, urgency ENUM('Normal','Emergency') NOT NULL DEFAULT 'Normal',
 status ENUM('Open','Fulfilled','Closed') NOT NULL DEFAULT 'Open', contact_consent BOOLEAN NOT NULL DEFAULT FALSE,
 public_contact_consent BOOLEAN NOT NULL DEFAULT FALSE,
 tracking_code VARCHAR(64) NOT NULL UNIQUE, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 INDEX request_matching_idx (blood_group, city, status)
);
CREATE TABLE IF NOT EXISTS responses (
 donor_id BIGINT NOT NULL, request_id BIGINT NOT NULL,
 response ENUM('Accepted','Declined') NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 PRIMARY KEY(donor_id, request_id),
 FOREIGN KEY(donor_id) REFERENCES donors(id) ON DELETE CASCADE,
 FOREIGN KEY(request_id) REFERENCES blood_requests(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS donations (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, donor_id BIGINT NOT NULL, request_id BIGINT NULL,
 donation_date DATE NOT NULL, location VARCHAR(160) NOT NULL, units INT UNSIGNED NOT NULL DEFAULT 1,
 status ENUM('Pending','Completed','Cancelled') NOT NULL DEFAULT 'Pending',
 FOREIGN KEY(donor_id) REFERENCES donors(id) ON DELETE CASCADE,
 FOREIGN KEY(request_id) REFERENCES blood_requests(id) ON DELETE SET NULL
);
