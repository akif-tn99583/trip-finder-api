-- Add JSONB column for AvailablePromoRulesDTO
ALTER TABLE trip_request
ADD COLUMN available_promo_rule JSONB;
-- Add JSONB column for promo rules inside TripTracker
ALTER TABLE trip_tracker
ADD COLUMN available_promo_rule JSONB;