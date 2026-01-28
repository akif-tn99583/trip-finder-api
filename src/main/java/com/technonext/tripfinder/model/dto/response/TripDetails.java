package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LatLng;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TripDetails {

    @JsonProperty("distance_meters")
    private Double distanceMeters;

    @JsonProperty("distance_km")
    private Double distanceKm;

    @JsonProperty("duration_seconds")
    private Double durationSeconds;

    @JsonProperty("confidence")
    private Double confidence;

    @JsonProperty("source")
    private String source;

    @JsonProperty("matched_route")
    private List<LatLng> matchedRoute;
}