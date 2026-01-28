-- Create trip_search_request table
CREATE TABLE trip_search_request (
    id BIGSERIAL PRIMARY KEY,
    trip_search_id UUID NOT NULL UNIQUE,
    user_id VARCHAR(255) NOT NULL,
    description TEXT,
    passenger_type VARCHAR(50),
    pickup_time TIMESTAMP,
    trip_type VARCHAR(50),
    suggested_service_id VARCHAR(255),
    suggested_service_name VARCHAR(255),
    service_category VARCHAR(50),
    schedule_type VARCHAR(50),
    booking_type VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_trip_search_request_user_id ON trip_search_request(user_id);
CREATE INDEX idx_trip_search_request_trip_search_id ON trip_search_request(trip_search_id);

-- Create trip_search_location table
CREATE TABLE trip_search_location (
    id BIGSERIAL PRIMARY KEY,
    trip_search_request_id BIGINT NOT NULL,
    location_type VARCHAR(50) NOT NULL,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    address TEXT,
    geocode_name VARCHAR(500),
    category VARCHAR(50),
    source VARCHAR(50),
    accuracy VARCHAR(100),
    place_id VARCHAR(255),
    CONSTRAINT fk_trip_search_location_request FOREIGN KEY (trip_search_request_id)
        REFERENCES trip_search_request(id) ON DELETE CASCADE
);

CREATE INDEX idx_trip_search_location_request_id ON trip_search_location(trip_search_request_id);

-- Create trip_search_response table
CREATE TABLE trip_search_response (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    trip_search_id UUID NOT NULL UNIQUE,
    calculate_on_type_only BOOLEAN,
    time_unit VARCHAR(50),
    distance_unit VARCHAR(50),
    source_to_pickup_eta_duration VARCHAR(100),
    status VARCHAR(50),
    service_count INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_trip_search_response_user_id ON trip_search_response(user_id);
CREATE INDEX idx_trip_search_response_trip_search_id ON trip_search_response(trip_search_id);

-- Create trip_search_response_services table
CREATE TABLE trip_search_response_services (
    id BIGSERIAL PRIMARY KEY,
    trip_search_response_id BIGINT NOT NULL,
    seat_capacity VARCHAR(50),
    display_name VARCHAR(255),
    description TEXT,
    tags TEXT,
    service_type VARCHAR(50),
    service_option VARCHAR(50),
    booking_type VARCHAR(50),
    service_category VARCHAR(50),
    trip_type VARCHAR(50),
    schedule_type VARCHAR(50),
    pick_up_eta INTEGER,
    drop_off_eta INTEGER,
    pick_up_distance DOUBLE PRECISION,
    drop_off_distance DOUBLE PRECISION,
    drop_off_distance_km DOUBLE PRECISION,
    route_segments TEXT,
    actual_suggested_fare INTEGER,
    suggested_fare INTEGER,
    max_fare INTEGER,
    min_fare INTEGER,
    increase_steps INTEGER,
    decrease_steps INTEGER,
    currency VARCHAR(10),
    bidding_allowed BOOLEAN,
    bid_step_amount VARCHAR(50),
    promo_campaign_ids TEXT,
    CONSTRAINT fk_trip_search_response_services_response FOREIGN KEY (trip_search_response_id)
        REFERENCES trip_search_response(id) ON DELETE CASCADE
);

CREATE INDEX idx_trip_search_response_services_response_id ON trip_search_response_services(trip_search_response_id);

-- Create trip_search_response_promo table
CREATE TABLE trip_search_response_promo (
    id BIGSERIAL PRIMARY KEY,
    trip_search_response_services_id BIGINT NOT NULL,
    campaign_id VARCHAR(255),
    campaign_name VARCHAR(255),
    promo_code VARCHAR(100),
    promo_type VARCHAR(50),
    discount_display VARCHAR(255),
    CONSTRAINT fk_trip_search_response_promo_services FOREIGN KEY (trip_search_response_services_id)
        REFERENCES trip_search_response_services(id) ON DELETE CASCADE
);

CREATE INDEX idx_trip_search_response_promo_services_id ON trip_search_response_promo(trip_search_response_services_id);

-- Create trip_request table
CREATE TABLE trip_request (
    id BIGSERIAL PRIMARY KEY,
    client_trip_request_id VARCHAR(255) NOT NULL UNIQUE,
    trip_search_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    suggested_service_id VARCHAR(255),
    suggested_service_name VARCHAR(255),
    auto_accept BOOLEAN,
    seat_capacity VARCHAR(50),
    display_name VARCHAR(255),
    description TEXT,
    tag VARCHAR(255),
    preferences TEXT,
    status VARCHAR(50),
    service_type VARCHAR(50),
    service_option VARCHAR(50),
    booking_type VARCHAR(50),
    service_category VARCHAR(50),
    trip_type VARCHAR(50),
    schedule_type VARCHAR(50),
    time_unit VARCHAR(50),
    distance_unit VARCHAR(50),
    pick_up_eta INTEGER,
    drop_off_eta INTEGER,
    pick_up_distance DOUBLE PRECISION,
    drop_off_distance DOUBLE PRECISION,
    drop_off_distance_km DOUBLE PRECISION,
    route_segments TEXT,
    actual_suggested_fare DOUBLE PRECISION,
    suggested_fare DOUBLE PRECISION,
    offered_fare DOUBLE PRECISION,
    max_fare DOUBLE PRECISION,
    min_fare DOUBLE PRECISION,
    increase_steps TEXT,
    decrease_steps TEXT,
    currency VARCHAR(10),
    bidding_allowed BOOLEAN,
    is_changed_promo BOOLEAN,
    suggested_promo_camp_id VARCHAR(255),
    suggested_promo_code VARCHAR(100),
    applied_promo_camp_id VARCHAR(255),
    applied_promo_code VARCHAR(100),
    requested_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_trip_request_user_id ON trip_request(user_id);
CREATE INDEX idx_trip_request_client_trip_request_id ON trip_request(client_trip_request_id);
CREATE INDEX idx_trip_request_trip_search_id ON trip_request(trip_search_id);

-- Create trip_request_location table
CREATE TABLE trip_request_location (
    id BIGSERIAL PRIMARY KEY,
    trip_request_id BIGINT NOT NULL,
    location_type VARCHAR(50) NOT NULL,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    address TEXT,
    geocode_name VARCHAR(500),
    category VARCHAR(50),
    source VARCHAR(50),
    accuracy VARCHAR(100),
    place_id VARCHAR(255),
    CONSTRAINT fk_trip_request_location_request FOREIGN KEY (trip_request_id)
        REFERENCES trip_request(id) ON DELETE CASCADE
);

CREATE INDEX idx_trip_request_location_request_id ON trip_request_location(trip_request_id);

-- Create driver_location table
CREATE TABLE driver_location (
    id SERIAL PRIMARY KEY,
    driver_id VARCHAR(255),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    trip_request_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_driver_location_trip_request FOREIGN KEY (trip_request_id)
        REFERENCES trip_request(id) ON DELETE CASCADE
);

CREATE INDEX idx_driver_location_trip_request_id ON driver_location(trip_request_id);
CREATE INDEX idx_driver_location_driver_id ON driver_location(driver_id);

-- Create trip_response table
CREATE TABLE trip_response (
    id BIGSERIAL PRIMARY KEY,
    client_trip_request_id VARCHAR(255),
    session_id VARCHAR(255),
    status VARCHAR(50),
    created_at VARCHAR(255),
    session_timeout_at VARCHAR(255),
    message TEXT
);

CREATE INDEX idx_trip_response_client_trip_request_id ON trip_response(client_trip_request_id);
CREATE INDEX idx_trip_response_session_id ON trip_response(session_id);

-- Create trip_tracker table
CREATE TABLE trip_tracker (
    id BIGSERIAL PRIMARY KEY,
    trip_id VARCHAR(255) NOT NULL UNIQUE,
    trip_search_id VARCHAR(255),
    trip_request_id VARCHAR(255),
    user_id VARCHAR(255) NOT NULL,
    paired_driver_id VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    service_type VARCHAR(50),
    service_option VARCHAR(50),
    booking_type VARCHAR(50),
    service_category VARCHAR(50),
    trip_type VARCHAR(50),
    schedule_type VARCHAR(50),
    time_unit VARCHAR(50),
    distance_unit VARCHAR(50),
    pick_up_eta INTEGER,
    final_pick_up_eta INTEGER,
    drop_off_eta INTEGER,
    final_drop_off_eta INTEGER,
    pick_up_distance DOUBLE PRECISION,
    final_pick_up_distance DOUBLE PRECISION,
    drop_off_distance DOUBLE PRECISION,
    final_drop_off_distance DOUBLE PRECISION,
    drop_off_distance_km DOUBLE PRECISION,
    final_drop_off_distance_km DOUBLE PRECISION,
    route_segments TEXT,
    final_route_segments TEXT,
    actual_suggested_fare DOUBLE PRECISION,
    suggested_fare DOUBLE PRECISION,
    offered_fare DOUBLE PRECISION,
    final_fare DOUBLE PRECISION,
    max_fare DOUBLE PRECISION,
    min_fare DOUBLE PRECISION,
    increase_steps TEXT,
    decrease_steps TEXT,
    currency VARCHAR(10),
    bidding_allowed BOOLEAN,
    is_changed_promo BOOLEAN,
    suggested_promo_camp_id VARCHAR(255),
    suggested_promo_code VARCHAR(100),
    applied_promo_camp_id VARCHAR(255),
    applied_promo_code VARCHAR(100),
    preferences TEXT,
    tags TEXT,
    paired_at TIMESTAMP,
    goto_pick_up_at TIMESTAMP,
    arrived_at TIMESTAMP,
    started_at TIMESTAMP,
    ended_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    cancelled_by VARCHAR(50),
    cancel_reason TEXT,
    driver_current_lat DOUBLE PRECISION,
    driver_current_lng DOUBLE PRECISION,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_trip_tracker_trip_id ON trip_tracker(trip_id);
CREATE INDEX idx_trip_tracker_user_id ON trip_tracker(user_id);
CREATE INDEX idx_trip_tracker_paired_driver_id ON trip_tracker(paired_driver_id);
CREATE INDEX idx_trip_tracker_status ON trip_tracker(status);

-- Create trip_tracker_location table
CREATE TABLE trip_tracker_location (
    id BIGSERIAL PRIMARY KEY,
    trip_tracker_id BIGINT NOT NULL,
    location_type VARCHAR(50) NOT NULL,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    address TEXT,
    geocode_name VARCHAR(500),
    category VARCHAR(50),
    source VARCHAR(50),
    accuracy VARCHAR(100),
    place_id VARCHAR(255),
    CONSTRAINT fk_trip_tracker_location_tracker FOREIGN KEY (trip_tracker_id)
        REFERENCES trip_tracker(id) ON DELETE CASCADE
);

CREATE INDEX idx_trip_tracker_location_tracker_id ON trip_tracker_location(trip_tracker_id);