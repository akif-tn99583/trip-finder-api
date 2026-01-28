-- Add completed_at column to track trip completion time
ALTER TABLE trip_tracker_location
ADD COLUMN completed_at TIMESTAMP;


