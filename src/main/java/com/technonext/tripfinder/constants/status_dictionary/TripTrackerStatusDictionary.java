package com.technonext.tripfinder.constants.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TripTrackerStatusDictionary implements CommonStatusProperties {
    // Status code: (service_code + controller_code + message_serial_number + success/error) EX: 127-001-0001-0

    // Success code & messages
    TRIP_STATUS_GO_TO_PICK_UP_UPDATE_SUCCESSFUL("127-004-0001-0", "Trip status `Go to pickup` updated successfully"),
    TRIP_STATUS_ARRIVED_UPDATE_SUCCESSFUL( "127-004-0002-0", "Trip status Arrived updated successfully"),
    TRIP_STATUS_STARTED_UPDATE_SUCCESSFUL( "127-004-0003-0", "Trip status Start updated successfully"),
    TRIP_STATUS_STOPPAGE_UPDATE_SUCCESSFUL("127-004-0004-0", "Trip status Stoppage updated successfully"),
    TRIP_STATUS_END_UPDATE_SUCCESSFUL(      "127-004-0005-0", "Trip status End updated successfully"),
    TRIP_STATUS_CASH_COLLECTION_UPDATE_SUCCESSFUL("127-004-0006-0", "Trip status `Cash Collected` updated successfully"),
    CANCEL_RADIOS_CALCULATION_SUCCESSFUL(   "127-004-0007-0", "Radios calculated successfully"),
    TRIP_CANCELLATION_SUCCESSFUL(           "127-004-0008-0", "Trip cancellation successfully"),
    TRIP_DESTINATION_UPDATE_SUCCESSFUL(     "127-004-0009-0", "Destination/Stoppage updated successfully"),
    GET_TRIP_INFO_SUCCESSFUL(               "127-004-0010-0", "Get trip successfully"),
    GET_TRIP_STATUS_SUCCESSFUL(             "127-004-0011-0", "Get trip status successfully"),
    GET_STATUS_SUCCESSFUL(                  "127-004-0012-0","Get status successfully"),
    TRIP_DESTINATION_UPDATED_SUCCESSFUL(     "127-004-0013-0", "Destination/Stoppage updated successfully"),
    TRIP_FORWARD_DISPATCH_STOP_SUCCESSFUL(     "127-004-0014-0", "Forward dispatch stopped successfully"),
    GET_ONGOING_TRIP_STATUS_SUCCESSFUL(     "127-004-0015-0", "Ongoing trip status received successfully"),
    DRIVER_ALREADY_ARRIVED_FOR_TRIP(     "127-004-0016-0", "Driver already arrived for the trip"),
    DRIVER_ALREADY_START_FOR_TRIP(     "127-004-0016-0", "Driver already start for the trip"),
    DRIVER_ALREADY_AT_STOPPAGE_FOR_TRIP(     "127-004-0016-0", "Driver already at stoppage for the trip"),
    DRIVER_ALREADY_END_FOR_TRIP(     "127-004-0016-0", "Driver already end for the trip"),

    // Error code & messages
    INVALID_STATUS_ERROR(             "127-004-0001-1", "Invalid status. Must be 'accept', 'decline', or 'timeout'"),
    TRIP_CANCELLATION_ERROR(          "127-004-0002-1", "Trip cancellation failed"),
    TRIP_STATUS_ARRIVED_ERROR(        "127-004-0003-1", "Trip status Arrived failed"),
    TRIP_STATUS_START_ERROR(          "127-004-0004-1", "Trip status Start failed"),
    TRIP_STATUS_STOPPAGE_ERROR(       "127-004-0005-1", "Trip status Stoppage failed"),
    TRIP_STATUS_END_ERROR(            "127-004-0006-1", "Trip status End failed"),
    TRIP_STATUS_CASH_COLLECTION_ERROR("127-004-0007-1", "Trip status Cash Collected failed"),
    FAILED_TO_FETCH_NEARBY_DRIVER_ERROR("127-004-0008-1", "Failed to fetch nearby drivers"),
    FAILED_LOCATION_BELONGING_ERROR(  "127-004-0009-1", "Location does not belong to this trip"),
    TRIP_CONFIGURATION_NOT_FOUND_BY_NAME_AND_TYPE_ERROR(  "127-004-0010-1", "Trip configuration not found by name and type"),
    UPDATE_TRIP_NOT_FOUND_ERROR(      "127-004-0011-1", "Trip not found for ID: "),
    NO_TRIP_FOUND_ERROR(              "127-004-0012-1",  "No trip found for the given user ID :"),
    TRIP_TRACKER_NOT_FOUND_ERROR("127-004-0013-1",  "No trip found for the given trip ID"),
    YOU_HAVE_ALREADY_A_TRIP("127-004-0014-1",  "You have already a trip, Please complete the trip."),
    INVALID_STATUS(          "127-004-0015-1",  "Invalid status :"),
    INVALID_REQUEST(          "127-004-0016-1",  "Invalid request :"),
    NO_TRIP_TRACKER_FOUND_FOR_TRIP_ID("127-004-0017-1",  "No trip tracker found for trip ID :");

    private final String statusCode;
    private final String message;

}
