-- Add payment and promo-related columns to trip_search_response_services table
ALTER TABLE trip_search_response_services
    ADD company_get DECIMAL(19, 2),
    ADD driver_get DECIMAL(19, 2),
    ADD applied_promo_camp_id VARCHAR(255),
    ADD applied_promo_code VARCHAR(100),
    ADD applied_promo_amount DECIMAL(19, 2);