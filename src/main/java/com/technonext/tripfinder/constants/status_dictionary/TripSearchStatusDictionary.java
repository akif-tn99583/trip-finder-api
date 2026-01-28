package com.technonext.tripfinder.constants.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TripSearchStatusDictionary implements CommonStatusProperties {
    // Status code: (service_code + controller_code + message_serial_number + success/error) EX: 127-001-0001-0

    // Success code & messages
    TRIP_SEARCH_SUCCESS("127-001-0001-0", "Trip search successfully done"),

    // Error code & messages
    NO_SERVICE_FOUND_ERROR(         "127-001-0001-1", "No Service found"),
    FAILED_SUGGESTED_SERVICE_ERROR( "127-001-0002-1", "Failed to fetch services or trip"),
    FAILED_FETCH_ETA_ERROR(         "127-001-0003-1", "Failed to fetch ETA"),
    FAILED_FETCH_FARE_ERROR(        "127-001-0004-1", "Failed to fetch Fare"),
    FAILED_TO_BUILD_SERVICE_ENTITY_ERROR("127-001-0005-1", "Error building service entry for ServiceTypeOption"),
    FAILED_TO_FETCH_CITY_NAME_ERROR("127-001-0006-1", "Failed to fetch city code and name"),
    SERVICE_NOT_AVAILABLE_ERROR(    "127-001-0007-1", "Service not available for the selected type"),
    TRIP_SEARCH_PROCESS_FAILED(     "127-001-0008-1", "Trip search process failed");

    private final String statusCode;
    private final String message;

}
