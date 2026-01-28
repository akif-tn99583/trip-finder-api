package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum TripRequestStatus {

    @JsonProperty("requested") REQUESTED,
    @JsonProperty("accept") ACCEPT,
    @JsonProperty("cancelled") CANCELLED,
    @JsonProperty("expired") EXPIRED

}
