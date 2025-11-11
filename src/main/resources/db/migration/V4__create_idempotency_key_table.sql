CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS idempotency_key(
    id VARCHAR(255) PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id VARCHAR(255) NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_idempotency_key_booking_id ON idempotency_key(booking_id);