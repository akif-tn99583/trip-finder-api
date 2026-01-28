
-- Add payment method enum column
ALTER TABLE trip_tracker
ADD COLUMN payment_method VARCHAR(50);

-- Add trip end response JSONB column
ALTER TABLE trip_tracker
ADD COLUMN trip_end_response JSONB;
