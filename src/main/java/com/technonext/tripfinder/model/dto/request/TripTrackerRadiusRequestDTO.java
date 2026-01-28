package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LatLng;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripTrackerRadiusRequestDTO {

    @NotBlank(message = "trip_id is required")
    @JsonProperty("trip_id")
    private String tripId;

    @NotNull(message = "current_location is required")
    @JsonProperty("current_location")
    private LatLng currentLocation;

    @NotNull(message = "pickup_location is required")
    @JsonProperty("pickup_location")
    private LatLng pickupLocation;

    @JsonProperty("distance_travelled")
    private Double distanceTravelled; // in meters (optional)

    @JsonProperty("total_distance")
    private Double totalDistance; // in meters (optional)
}
