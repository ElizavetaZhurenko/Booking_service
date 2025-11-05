CREATE TABLE IF NOT EXISTS bookings
(
    id         VARCHAR(255) PRIMARY KEY,
    user_id    VARCHAR(255)   NOT NULL,
    seat_id    VARCHAR(255)   NOT NULL REFERENCES seats (id) ON DELETE CASCADE,
    status     VARCHAR(255)   NOT NULL,
    expires_at TIMESTAMP      NOT NULL,
    version    BIGINT
);

CREATE INDEX IF NOT EXISTS idx_bookings_seat_status ON bookings (seat_id, status);
CREATE INDEX IF NOT EXISTS idx_bookings_expires_at_status ON bookings (expires_at, status);
CREATE INDEX IF NOT EXISTS idx_bookings_user_id ON bookings (user_id);