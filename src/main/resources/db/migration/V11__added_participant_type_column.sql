-- Add participation_type column
ALTER TABLE cancellation_reason
ADD COLUMN participant_type VARCHAR(50) NOT NULL DEFAULT 'RIDER';

-- Add constraint
ALTER TABLE cancellation_reason
ADD CONSTRAINT chk_participant_type
CHECK (participant_type IN ('DRIVER', 'RIDER'));

-- Add index for new filter
CREATE INDEX idx_cancellation_reason_participant_trip
    ON cancellation_reason(is_active, participant_type, trip_state)
    WHERE is_active = true;-- Add index for new filter

-- Update existing data (optional - set defaults)
UPDATE cancellation_reason
SET participant_type = 'RIDER'
WHERE trip_state IN ('TRIP_REQUEST', 'TRIP_TRACK');