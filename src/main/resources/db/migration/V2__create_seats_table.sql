CREATE TABLE IF NOT EXISTS seats
(
    id       VARCHAR(255) PRIMARY KEY,
    event_id VARCHAR(255) NOT NULL REFERENCES events (id) ON DELETE CASCADE,
    row      VARCHAR(50)  NOT NULL,
    number   INT          NOT NULL,
    status   VARCHAR(50)  NOT NULL
);