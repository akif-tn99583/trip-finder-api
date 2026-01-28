CREATE TABLE suggested_service (
    id SERIAL PRIMARY KEY,
    suggested_service_name VARCHAR(50) UNIQUE,
    suggested_service_code VARCHAR(30) UNIQUE,
    image_url VARCHAR(255),
    is_admin_boosted BOOLEAN DEFAULT FALSE,
    deep_link VARCHAR(255),
    trending BOOLEAN DEFAULT FALSE
);


CREATE TABLE suggested_service_mapping (
    id SERIAL PRIMARY KEY,
    suggested_service_id INT NOT NULL,
    service_type VARCHAR(50),
    service_option VARCHAR(50),
    booking_type VARCHAR(50),
    schedule_type VARCHAR(50),
    service_category VARCHAR(50),
    trip_type VARCHAR(50),
    display_name VARCHAR(100),
    description TEXT,
    is_admin_boosted BOOLEAN DEFAULT FALSE,

    CONSTRAINT fk_suggested_service
        FOREIGN KEY (suggested_service_id)
        REFERENCES suggested_service(id)
        ON DELETE CASCADE,

    CONSTRAINT unique_service_combination UNIQUE (
        suggested_service_id,
        service_type,
        service_option,
        booking_type,
        schedule_type,
        service_category,
        trip_type
    )
);
