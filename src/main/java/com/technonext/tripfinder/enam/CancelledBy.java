package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CancelledBy {

    @JsonProperty("user") USER,
    @JsonProperty("driver") DRIVER,
    @JsonProperty("participant") PARTICIPANT,
    @JsonProperty("system") SYSTEM

}
