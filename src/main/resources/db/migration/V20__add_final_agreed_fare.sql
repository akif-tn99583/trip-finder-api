-- __define-ocg__ add final agreed fare to trip tables

ALTER TABLE trip_tracker
ADD COLUMN final_agreed_fare DOUBLE PRECISION;

ALTER TABLE trip_request
ADD COLUMN final_agreed_fare DOUBLE PRECISION;
