package com.technonext.tripfinder.constants.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TripRequestStatusDictionary implements CommonStatusProperties {
    // Status code: (service_code + controller_code + message_serial_number + success/error) EX: 127-001-0001-0

    // Success code & messages
    TRIP_REQUEST_SUCCESS(               "127-002-0001-0", "Trip request successfully done"),
    TRIP_PARTICIPANT_REQUEST_SUCCESS(   "127-002-0002-0", "Trip participant request successfully done"),
    TRIP_REQUEST_CANCEL_SUCCESSFUL(     "127-002-0003-0", "Trip request cancelled successfully"),
    PARTICIPANT_SEARCHING_SUCCESSFUL(   "127-002-0004-0", "Participant is searching for trip"),
    TRIP_REQUEST_CURRENT_STATUS_SUCCESSFUL(   "127-002-0005-0", "Trip request current status retrieved successfully"),

    // Error code & messages
    INVALID_STATUS_ERROR(       "127-002-0001-1", "Invalid status. Must be 'accept', 'decline', or 'timeout'"),
    USER_ACTION_REQUIRED_ERROR( "127-002-0002-1", "Accepted driver id is required for user accept action"),
    DRIVER_ALREADY_PAIRED_ERROR( "127-002-0003-1", "Driver already paired with another user"),
    TRIP_ALREADY_CANCEL_ERROR(  "127-002-0004-1", "Trip already cancelled"),
    TRIP_RESPONSE_NOT_FOUND_ERROR("127-002-0005-1", "Trip response not found for given trip request"),
    DRIVER_NO_FOUND_BY_THIS_ID("127-002-0006-1", "Driver info not found by this id:"),
    TRIP_REQUEST_NOT_FOUND_BY_THIS_TRIP_REQUEST_ID("127-002-0007-1", "Trip request not found by this TripRequestId: ");

    private final String statusCode;
    private final String message;

}
