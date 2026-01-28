ALTER TABLE trip_cancellation_fee
ADD COLUMN IF NOT EXISTS cancellation_fee DECIMAL(19, 2) DEFAULT 0.00;