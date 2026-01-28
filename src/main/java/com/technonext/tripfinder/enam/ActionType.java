package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ActionType {
    @JsonProperty("trip_new_ride_request_scheduled")
    TRIP_NEW_RIDE_REQUEST_SCHEDULED,

    @JsonProperty("trip_user_accepted_bid")
    TRIP_USER_ACCEPTED_BID,

    @JsonProperty("trip_user_cancelled_trip_after_tag")
    TRIP_USER_CANCELLED_TRIP_AFTER_TAG,

    @JsonProperty("trip_ongoing_ride")
    TRIP_ONGOING_RIDE,

    @JsonProperty("trip_user_added_stoppage")
    TRIP_USER_ADDED_STOPPAGE,

    @JsonProperty("trip_user_edited_destination")
    TRIP_USER_EDITED_DESTINATION,

    @JsonProperty("trip_forward_dispatch")
    TRIP_FORWARD_DISPATCH,

    @JsonProperty("trip_forward_dispatch_request_declined_by_driver")
    TRIP_FORWARD_DISPATCH_REQUEST_DECLINED_BY_DRIVER,

    @JsonProperty("trip_user_send_message")
    TRIP_USER_SEND_MESSAGE,

    @JsonProperty("trip_searching_driver")
    TRIP_SEARCHING_DRIVER,

    @JsonProperty("trip_driver_found")
    TRIP_DRIVER_FOUND,

    @JsonProperty("trip_counter_offer")
    TRIP_COUNTER_OFFER,

    @JsonProperty("trip_auto_tag_cancelled")
    TRIP_AUTO_TAG_CANCELLED,

    @JsonProperty("trip_driver_nearby")
    TRIP_DRIVER_NEARBY,

    @JsonProperty("trip_driver_reached")
    TRIP_DRIVER_REACHED,

    @JsonProperty("trip_started")
    TRIP_STARTED,

    @JsonProperty("trip_finished")
    TRIP_FINISHED,

    @JsonProperty("trip_cancelled")
    TRIP_CANCELLED,

    @JsonProperty("trip_skipped_rating")
    TRIP_SKIPPED_RATING
}
