ALTER TABLE driver_location
ADD COLUMN service_type VARCHAR(50),
ADD COLUMN service_option VARCHAR(50),
ADD COLUMN vehicle_name VARCHAR(255),
ADD COLUMN vehicle_model VARCHAR(255),
ADD COLUMN vehicle_brand VARCHAR(255),
ADD COLUMN vehicle_year INTEGER,
ADD COLUMN vehicle_color VARCHAR(100),
ADD COLUMN number_plate VARCHAR(50);