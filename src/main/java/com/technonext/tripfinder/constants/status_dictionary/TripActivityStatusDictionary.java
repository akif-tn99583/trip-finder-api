package com.technonext.tripfinder.constants.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TripActivityStatusDictionary implements CommonStatusProperties {
    // Status code: (service_code + controller_code + message_serial_number + success/error) EX: 127-001-0001-0

    // Success code & messages
    TRIP_ACTIVITY_GRT_SUCCESSFULLY("127-007-0001-0", "Trip activity retrieved successfully"),

    // Error code & messages
    NO_TRIP_ACTIVITY("127-007-0001-1", "No trip found for the given trip ID"),
    NO_DRIVER_DETAILS_FOUND_FROM_DRIVER_SERVICE("127-007-0002-1", "No driver details found from driver service"),
    INVALID_USER_TYPE("127-007-0003-1", "Invalid user type. Must be either 'USER' or 'DRIVER'");

    private final String statusCode;
    private final String message;

}
