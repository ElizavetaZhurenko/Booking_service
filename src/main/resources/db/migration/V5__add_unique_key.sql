ALTER TABLE events
ADD CONSTRAINT unique_event UNIQUE (name, date)