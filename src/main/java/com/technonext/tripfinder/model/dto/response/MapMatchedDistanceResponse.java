package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MapMatchedDistanceResponse {

    @JsonProperty("status")
    private String status;

    @JsonProperty("participant_id")
    private String participantId;

    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("distance_meters")
    private Double distanceMeters;

    @JsonProperty("distance_km")
    private Double distanceKm;

    @JsonProperty("method")
    private String method;

    @JsonProperty("message")
    private String message;
}
