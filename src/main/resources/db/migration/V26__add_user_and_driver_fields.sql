-- =========================
-- trip_request table
-- =========================
ALTER TABLE trip_request
ADD COLUMN user_name VARCHAR(255),
ADD COLUMN paired_driver_id VARCHAR(64),
ADD COLUMN paired_driver_name VARCHAR(255),
ADD COLUMN payment_method VARCHAR(50);

-- =========================
-- trip_tracker table
-- =========================
ALTER TABLE trip_tracker
ADD COLUMN user_name VARCHAR(255),
ADD COLUMN paired_driver_name VARCHAR(255);

-- =========================
-- driver_location table
-- =========================
ALTER TABLE driver_location
ADD COLUMN driver_name VARCHAR(255);
