package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum PassengerType {

    @JsonProperty("self") SELF,
    @JsonProperty("other") OTHER

}
