-- ============================================================
-- Customer Management System - DML (Seed Data)
-- ============================================================
USE cms_db;

-- ─── Countries ──────────────────────────────────────────────
INSERT INTO country (code, name) VALUES
('LK', 'Sri Lanka'),
('IN', 'India'),
('US', 'United States'),
('GB', 'United Kingdom'),
('AU', 'Australia'),
('CA', 'Canada'),
('SG', 'Singapore'),
('AE', 'United Arab Emirates'),
('DE', 'Germany'),
('FR', 'France');

-- ─── Cities ─────────────────────────────────────────────────
INSERT INTO city (name, country_id) VALUES
-- Sri Lanka
('Colombo',       1),
('Kandy',         1),
('Galle',         1),
('Jaffna',        1),
('Negombo',       1),
('Matara',        1),
-- India
('Mumbai',        2),
('Delhi',         2),
('Bangalore',     2),
('Chennai',       2),
-- United States
('New York',      3),
('Los Angeles',   3),
('Chicago',       3),
('Houston',       3),
-- United Kingdom
('London',        4),
('Manchester',    4),
('Birmingham',    4),
-- Australia
('Sydney',        5),
('Melbourne',     5),
('Brisbane',      5),
-- Canada
('Toronto',       6),
('Vancouver',     6),
-- Singapore
('Singapore',     7),
-- UAE
('Dubai',         8),
('Abu Dhabi',     8),
-- Germany
('Berlin',        9),
('Munich',        9),
-- France
('Paris',        10),
('Lyon',         10);

-- ─── Sample Customers ────────────────────────────────────────
INSERT INTO customer (name, date_of_birth, nic_number) VALUES
('Amal Perera',    '1990-03-15', '900745123V'),
('Kumari Silva',   '1985-07-22', '857035678V'),
('Nimal Fernando', '1995-11-08', '952125890V'),
('Priya Jayawardena','1992-06-30','924815234V'),
('Saman Wickrama', '1988-01-17', '880174567V');

-- Mobile numbers for sample customers
INSERT INTO mobile_number (customer_id, number) VALUES
(1, '+94771234567'),
(1, '+94112345678'),
(2, '+94779876543'),
(3, '+94761112233'),
(4, '+94754445566'),
(5, '+94770001122');

-- Addresses for sample customers
INSERT INTO address (customer_id, address_line1, address_line2, city_id) VALUES
(1, '12 Galle Road',    'Kollupitiya',  1),
(2, '45 Peradeniya Rd', NULL,           2),
(3, '7 Fort Street',    'Fort',         3),
(4, '23 Hospital Rd',   'Nugegoda',     1),
(5, '88 Sea Street',    'Negombo',      5);

-- Family links (bidirectional pairs)
INSERT INTO family_member (customer_id, family_member_id) VALUES
(1, 2),
(2, 1),
(3, 4),
(4, 3);
