package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ParticipantStatus {

    @JsonProperty("accept") ACCEPT,
    @JsonProperty("reject") REJECT,
    @JsonProperty("timeout") TIMEOUT

}
