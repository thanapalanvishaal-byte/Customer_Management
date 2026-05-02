-- ============================================================
-- Customer Management System - DDL
-- MariaDB
-- ============================================================

CREATE DATABASE IF NOT EXISTS cms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cms_db;

-- ─── Master Data ────────────────────────────────────────────

CREATE TABLE country (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    code    VARCHAR(3)  NOT NULL UNIQUE,
    name    VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE city (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    country_id BIGINT NOT NULL,
    CONSTRAINT fk_city_country FOREIGN KEY (country_id) REFERENCES country(id),
    UNIQUE KEY uq_city_country (name, country_id)
);

-- ─── Core Customer ──────────────────────────────────────────

CREATE TABLE customer (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(200)  NOT NULL,
    date_of_birth DATE          NOT NULL,
    nic_number   VARCHAR(20)   NOT NULL UNIQUE,
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_customer_nic  ON customer(nic_number);
CREATE INDEX idx_customer_name ON customer(name);

-- ─── Mobile Numbers ─────────────────────────────────────────

CREATE TABLE mobile_number (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT       NOT NULL,
    number      VARCHAR(20)  NOT NULL,
    CONSTRAINT fk_mobile_customer FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE
);

CREATE INDEX idx_mobile_customer ON mobile_number(customer_id);

-- ─── Addresses ──────────────────────────────────────────────

CREATE TABLE address (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id  BIGINT       NOT NULL,
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city_id      BIGINT       NOT NULL,
    CONSTRAINT fk_address_customer FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE,
    CONSTRAINT fk_address_city     FOREIGN KEY (city_id)     REFERENCES city(id)
);

CREATE INDEX idx_address_customer ON address(customer_id);

-- ─── Family Members ─────────────────────────────────────────

CREATE TABLE family_member (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id        BIGINT NOT NULL,   -- the "owner"
    family_member_id   BIGINT NOT NULL,   -- also a customer
    CONSTRAINT fk_fm_customer      FOREIGN KEY (customer_id)      REFERENCES customer(id) ON DELETE CASCADE,
    CONSTRAINT fk_fm_family_member FOREIGN KEY (family_member_id) REFERENCES customer(id) ON DELETE CASCADE,
    UNIQUE KEY uq_family_pair (customer_id, family_member_id),
    CHECK (customer_id <> family_member_id)
);

CREATE INDEX idx_fm_customer ON family_member(customer_id);
