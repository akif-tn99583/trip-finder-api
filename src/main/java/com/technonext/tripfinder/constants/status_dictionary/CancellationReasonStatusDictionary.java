package com.technonext.tripfinder.constants.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CancellationReasonStatusDictionary implements CommonStatusProperties {
    // Status code: (service_code + controller_code + message_serial_number + success/error) EX: 127-003-0001-0
    // Success code & messages
    CREATE_TRIP_CANCEL_REQUEST_SUCCESS(     "127-003-0001-0", "Cancellation reason created successfully"),
    FETCH_ALL_TRIP_CANCEL_REQUEST_SUCCESS(  "127-003-0002-0", "Cancellation reason fetched successfully"),
    GET_TRIP_CANCEL_REQUEST_BY_ID_SUCCESS(  "127-003-0003-0", "Cancellation reason fetched successfully by ID"),
    UPDATE_TRIP_CANCEL_REQUEST_SUCCESS(     "127-003-0004-0", "Cancellation reason updated successfully"),
    DELETE_TRIP_CANCEL_REQUEST_SUCCESS(     "127-003-0005-0", "Cancellation reason soft deleted successfully"),

    // Error code & messages
    PARTICIPANT_NOT_ALLOWED(      "127-003-0001-1", "Driver participant type is only allowed for TRIP_TRACK state"),
    CANCELLATION_REASON_NOT_FOUND("127-003-0002-1", "Cancellation reason not found with ID: "),
    TRIP_CANCEL_DUMMY_DATA_ERROR( "127-003-0003-1", "Dummy data exception");

    private final String statusCode;
    private final String message;

}
