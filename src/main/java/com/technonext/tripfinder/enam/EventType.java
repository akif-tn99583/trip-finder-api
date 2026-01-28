package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum EventType {

    @JsonProperty("trip") TRIP,
    @JsonProperty("app") APP,
    @JsonProperty("ops") OPS,
    @JsonProperty("online") ONLINE

}
