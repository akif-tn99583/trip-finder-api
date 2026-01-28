-- Add stoppage_order to trip_search_location
ALTER TABLE trip_search_location
ADD COLUMN stoppage_order INT;

-- Add stoppage_order to trip_tracker_location
ALTER TABLE trip_tracker_location
ADD COLUMN stoppage_order INT;

-- Add stoppage_order to trip_request_location
ALTER TABLE trip_request_location
ADD COLUMN stoppage_order INT;

-- Add stoppage_order to trip_tracker
ALTER TABLE trip_tracker
ADD COLUMN stoppage_order INT;

-- Add final_fare_breakdown to trip_tracker
ALTER TABLE trip_tracker
ADD COLUMN final_fare_breakdown JSONB;

