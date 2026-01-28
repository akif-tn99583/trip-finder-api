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
public class DistanceResponse {

    @JsonProperty("distance_meters")
    private Double distanceMeters;

    @JsonProperty("distance_km")
    private Double distanceKm;

    @JsonProperty("message")
    private String message;
}
