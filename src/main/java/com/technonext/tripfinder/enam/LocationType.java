package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum LocationType {

    @JsonProperty("source_location") SOURCE_LOCATION,
    @JsonProperty("new_current_location") NEW_CURRENT_LOCATION,
    @JsonProperty("pickup") PICKUP,
    @JsonProperty("drop") DROP,
    @JsonProperty("destination") DESTINATION,
    @JsonProperty("stoppage") STOPPAGE;

}
