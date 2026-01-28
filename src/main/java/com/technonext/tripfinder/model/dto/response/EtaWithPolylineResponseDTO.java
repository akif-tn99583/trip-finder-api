package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EtaWithPolylineResponseDTO {

    @JsonProperty("time_unit")
    private String timeUnit;

    @JsonProperty("distance_unit")
    private String distanceUnit;

    @JsonProperty("duration")
    private Double duration;

    @JsonProperty("distance")
    private Double distance;

    @JsonProperty("start_location")
    private Location startLocation;

    @JsonProperty("end_location")
    private Location endLocation;

    @JsonProperty("routes")
    private List<Route> routes;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Route {

        @JsonProperty("distance")
        private Double distance;

        @JsonProperty("duration")
        private Double duration;

        @JsonProperty("polyline")
        private String polyline;

        @JsonProperty("waypoint_order")
        private Integer waypointOrder;

        @JsonProperty("start_location")
        private Location startLocation;

        @JsonProperty("end_location")
        private Location endLocation;
    }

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

}
