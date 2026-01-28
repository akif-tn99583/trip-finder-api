
ALTER TABLE trip_tracker
ADD COLUMN rating_by_driver_status VARCHAR(32),
ADD COLUMN rating_by_user_status   VARCHAR(32),
ADD COLUMN rating_value_by_user    INTEGER,
ADD COLUMN rating_value_by_driver  INTEGER;
