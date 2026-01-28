package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum DriverTripStatus {

    @JsonProperty("go_to_pickup") GO_TO_PICKUP,
    @JsonProperty("arrived") ARRIVED,
    @JsonProperty("start") START,
    @JsonProperty("stoppage") STOPPAGE,
    @JsonProperty("end") END,
    @JsonProperty("cash_collected") CASH_COLLECTED,
    @JsonProperty("cancelled") CANCELLED

}