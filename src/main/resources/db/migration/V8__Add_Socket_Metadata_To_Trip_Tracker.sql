-- Add socket_metadata column with JSONB type
ALTER TABLE trip_tracker
ADD COLUMN socket_metadata JSONB;