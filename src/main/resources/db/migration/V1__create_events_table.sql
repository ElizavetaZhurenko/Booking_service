CREATE SEQUENCE IF NOT EXISTS event_seq START 1 INCREMENT 1;

CREATE TABLE IF NOT EXISTS events
(
    id   VARCHAR(255) PRIMARY KEY NOT NULL,
    name VARCHAR(255)             NOT NULL,
    date TIMESTAMP                NOT NULL
);

CREATE OR REPLACE FUNCTION generate_event_id()
    RETURNS trigger AS
$$
BEGIN
    IF NEW.id IS NULL THEN
        NEW.id := 'concert-' || nextval('event_seq');
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER set_event_id
    BEFORE INSERT
    ON events
    FOR EACH ROW
EXECUTE FUNCTION generate_event_id();