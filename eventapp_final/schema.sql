DROP DATABASE IF EXISTS event_management_system;
CREATE DATABASE event_management_system;
USE event_management_system;

CREATE TABLE users (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    email    VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role     VARCHAR(30)  NOT NULL,
    -- 1 = active, 0 = pending admin approval (volunteers only)
    approved TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE events (
    id   INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    date VARCHAR(50)  NOT NULL
);

CREATE TABLE tasks (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    title       VARCHAR(100) NOT NULL,
    assigned_to VARCHAR(100) NOT NULL,
    status      VARCHAR(30)  NOT NULL DEFAULT 'Pending'
);

CREATE TABLE event_registrations (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    user_email    VARCHAR(100) NOT NULL,
    event_id      INT NOT NULL,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_registration (user_email, event_id),
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE
);

-- Seed data (demo accounts — all pre-approved)
INSERT INTO users (email, password, role, approved) VALUES
    ('admin@event.com',      'admin123', 'admin',     1),
    ('audience@event.com',   'audience1', 'audience', 1),
    ('volunteer@event.com',  'volunteer1', 'volunteer', 1),
    ('volunteer2@event.com', 'volunteer1', 'volunteer', 1);

INSERT INTO events (name, date) VALUES
    ('Welcome Program', '2026-03-25'),
    ('Hackathon',       '2026-03-29');
