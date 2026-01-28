CREATE TABLE IF NOT EXISTS cancellation_reason (
    id BIGSERIAL PRIMARY KEY,
    reason VARCHAR(500) NOT NULL,
    trip_state VARCHAR(50) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),

    -- Add constraint to ensure trip_state has valid values
    CONSTRAINT chk_trip_state CHECK (trip_state IN ('TRIP_SEARCH', 'TRIP_REQUEST', 'TRIP_TRACK'))
    );

-- Create index for faster filtering
CREATE INDEX idx_cancellation_reason_active_state
    ON cancellation_reason(is_active, trip_state);

-- Create index for created_at for sorting
CREATE INDEX idx_cancellation_reason_created_at
    ON cancellation_reason(created_at DESC);