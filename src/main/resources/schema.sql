-- BloodLink tables. Safe to run more than once.

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
);

CREATE TABLE IF NOT EXISTS hospitals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    city VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    latitude DECIMAL(9,6) NULL,
    longitude DECIMAL(9,6) NULL,
    phone VARCHAR(20) NOT NULL,
    verified BOOLEAN NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_hospitals_user (user_id),
    CONSTRAINT fk_hospitals_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS donors (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    blood_group VARCHAR(10) NOT NULL,
    city VARCHAR(100) NOT NULL,
    area VARCHAR(100) NULL,
    latitude DECIMAL(9,6) NULL,
    longitude DECIMAL(9,6) NULL,
    phone VARCHAR(20) NOT NULL,
    birth_date DATE NOT NULL,
    available BOOLEAN NOT NULL,
    last_donation_date DATE NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_donors_user (user_id),
    INDEX idx_donors_city_group_available (city, blood_group, available),
    CONSTRAINT fk_donors_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS blood_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    hospital_id BIGINT NOT NULL,
    blood_group VARCHAR(10) NOT NULL,
    units_needed INT NOT NULL,
    units_fulfilled INT NOT NULL,
    urgency VARCHAR(20) NOT NULL,
    city VARCHAR(100) NOT NULL,
    area VARCHAR(100) NULL,
    latitude DECIMAL(9,6) NULL,
    longitude DECIMAL(9,6) NULL,
    note VARCHAR(300) NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    expires_at DATETIME NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_requests_hospital FOREIGN KEY (hospital_id) REFERENCES hospitals (id)
);

CREATE TABLE IF NOT EXISTS donations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    donor_id BIGINT NOT NULL,
    request_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    pledged_at DATETIME NOT NULL,
    completed_on DATE NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_donations_donor_request (donor_id, request_id),
    CONSTRAINT fk_donations_donor FOREIGN KEY (donor_id) REFERENCES donors (id),
    CONSTRAINT fk_donations_request FOREIGN KEY (request_id) REFERENCES blood_requests (id)
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    donor_id BIGINT NOT NULL,
    request_id BIGINT NULL,
    message VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL,
    seen BOOLEAN NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_donor FOREIGN KEY (donor_id) REFERENCES donors (id),
    CONSTRAINT fk_notifications_request FOREIGN KEY (request_id) REFERENCES blood_requests (id)
);
