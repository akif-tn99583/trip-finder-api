package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EtaWithPolylineRequestDTO {

    @JsonProperty("service")
    private ServiceCriteriaDTO service;

    @JsonProperty("origin")
    private Location origin;

    @JsonProperty("destination")
    private Location destination;

    @JsonProperty("mode")
    private String mode; // e.g., DRIVE, WALK, etc.

    @JsonProperty("waypoints")
    private List<Waypoint> waypoints;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Location {
        @JsonProperty("latitude")
        private Double latitude;

        @JsonProperty("longitude")
        private Double longitude;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Waypoint {
        @JsonProperty("stoppage")
        private Location stoppage;

        @JsonProperty("waypoint_order")
        private Integer waypointOrder;
    }

}
