package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripSearchDecisionEvent {
    @JsonProperty("trip_request_id")
    private String tripRequestId;
    @JsonProperty("continue_search")
    private Boolean continueSearch;
}
