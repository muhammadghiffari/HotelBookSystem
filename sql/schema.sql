-- ==========================================
-- Room Booking System — PostgreSQL Schema
-- ==========================================

-- Staff / Users
CREATE TABLE IF NOT EXISTS staff (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    username    VARCHAR(50)  UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN','RECEPTIONIST')),
    is_active   BOOLEAN      DEFAULT TRUE,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Room Types (lookup table)
CREATE TABLE IF NOT EXISTS room_types (
    id          SERIAL PRIMARY KEY,
    type_name   VARCHAR(50)     UNIQUE NOT NULL,
    description TEXT,
    base_price  DECIMAL(12,2)   NOT NULL
);

-- Rooms
CREATE TABLE IF NOT EXISTS rooms (
    id              SERIAL PRIMARY KEY,
    room_number     VARCHAR(10)   UNIQUE NOT NULL,
    room_type_id    INT           NOT NULL REFERENCES room_types(id),
    floor           INT           NOT NULL,
    capacity        INT           NOT NULL DEFAULT 2,
    price_per_night DECIMAL(12,2) NOT NULL,
    status          VARCHAR(20)   NOT NULL DEFAULT 'AVAILABLE'
                        CHECK (status IN ('AVAILABLE','OCCUPIED','MAINTENANCE','RESERVED')),
    description     TEXT,
    image_path      VARCHAR(255),
    created_at      TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);

-- Room Amenities (one-to-many)
CREATE TABLE IF NOT EXISTS room_amenities (
    id        SERIAL PRIMARY KEY,
    room_id   INT          NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
    amenity   VARCHAR(100) NOT NULL
);

-- Customers
CREATE TABLE IF NOT EXISTS customers (
    id             SERIAL PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    phone          VARCHAR(20),
    email          VARCHAR(100),
    id_card_number VARCHAR(50)  UNIQUE,
    address        TEXT,
    created_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Bookings
CREATE TABLE IF NOT EXISTS bookings (
    id            SERIAL PRIMARY KEY,
    booking_code  VARCHAR(20)   UNIQUE NOT NULL,
    room_id       INT           NOT NULL REFERENCES rooms(id),
    customer_id   INT           NOT NULL REFERENCES customers(id),
    checkin_date  DATE          NOT NULL,
    checkout_date DATE          NOT NULL,
    status        VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                      CHECK (status IN ('PENDING','CONFIRMED','CHECKED_IN','CHECKED_OUT','CANCELLED')),
    total_price   DECIMAL(12,2) NOT NULL,
    notes         TEXT,
    created_by    INT           REFERENCES staff(id),
    created_at    TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT valid_dates CHECK (checkout_date > checkin_date)
);

-- Payments
CREATE TABLE IF NOT EXISTS payments (
    id               SERIAL PRIMARY KEY,
    booking_id       INT           NOT NULL REFERENCES bookings(id),
    amount           DECIMAL(12,2) NOT NULL,
    payment_method   VARCHAR(20)   NOT NULL
                         CHECK (payment_method IN ('CASH','CREDIT_CARD','DEBIT_CARD','TRANSFER')),
    payment_date     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status           VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                         CHECK (status IN ('PENDING','COMPLETED','REFUNDED','FAILED')),
    reference_number VARCHAR(50),
    notes            TEXT
);

-- Audit Log (tracks all changes)
CREATE TABLE IF NOT EXISTS audit_log (
    id          SERIAL PRIMARY KEY,
    table_name  VARCHAR(50) NOT NULL,
    action      VARCHAR(10) NOT NULL,
    record_id   INT         NOT NULL,
    changed_by  INT         REFERENCES staff(id),
    changed_at  TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    description TEXT
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_bookings_room     ON bookings(room_id);
CREATE INDEX IF NOT EXISTS idx_bookings_customer ON bookings(customer_id);
CREATE INDEX IF NOT EXISTS idx_bookings_status   ON bookings(status);
CREATE INDEX IF NOT EXISTS idx_bookings_dates    ON bookings(checkin_date, checkout_date);
CREATE INDEX IF NOT EXISTS idx_payments_booking  ON payments(booking_id);
CREATE INDEX IF NOT EXISTS idx_rooms_status      ON rooms(status);

-- Seed Data
INSERT INTO room_types (type_name, description, base_price) VALUES
('STANDARD', 'Comfortable standard room', 500000),
('DELUXE',   'Deluxe room, city view',    800000),
('SUITE',    'Luxury suite, full amenities', 1500000),
('FAMILY',   'Spacious family room',      1200000)
ON CONFLICT DO NOTHING;

-- Admin password = "admin123" (change in production)
INSERT INTO staff (name, username, password_hash, role) VALUES
('Administrator', 'admin',
 '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
 'ADMIN')
ON CONFLICT (username) DO NOTHING;