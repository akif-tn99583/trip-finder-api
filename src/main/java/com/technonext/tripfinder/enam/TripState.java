package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum TripState {
    @JsonProperty("TRIP_SEARCH")
    TRIP_SEARCH,

    @JsonProperty("TRIP_REQUEST")
    TRIP_REQUEST,

    @JsonProperty("TRIP_TRACK")
    TRIP_TRACK

}
