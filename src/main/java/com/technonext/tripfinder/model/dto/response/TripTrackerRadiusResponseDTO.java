package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripTrackerRadiusResponseDTO {
    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("arrived_radius")
    private Double arrivedRadius; // in meters

    @JsonProperty("nearby_radius")
    private Double nearbyRadius; // in meters

    @JsonProperty("cancel_radius")
    private Double cancelRadius; // in meters

    @JsonProperty("message")
    private String message;
}
