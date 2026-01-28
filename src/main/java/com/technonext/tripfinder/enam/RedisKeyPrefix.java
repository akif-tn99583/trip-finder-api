package com.technonext.tripfinder.enam;
import com.fasterxml.jackson.annotation.JsonProperty;

public enum RedisKeyPrefix {

    @JsonProperty("trip_search_request") TRIP_SEARCH_REQUEST,

    @JsonProperty("trip_search_response") TRIP_SEARCH_RESPONSE;

    public String prefix() {
        return this.name().toLowerCase();
    }
}

