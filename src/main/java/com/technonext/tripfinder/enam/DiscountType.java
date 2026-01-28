package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum DiscountType {

    @JsonProperty("flat")
    FLAT,

    @JsonProperty("percentage")
    PERCENTAGE,

    @JsonProperty("free_ride")
    FREE_RIDE
}

