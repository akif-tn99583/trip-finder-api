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
public class PolylineResponseDTO {

    @JsonProperty("start_location")
    private Location startLocation;

    @JsonProperty("end_location")
    private Location endLocation;

    @JsonProperty("route")
    private Route route;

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

        @JsonProperty("segments")
        private List<Segment> segments;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Segment {

        @JsonProperty("waypoint_order")
        private Integer waypointOrder;

        @JsonProperty("distance")
        private Double distance;

        @JsonProperty("duration")
        private Double duration;

        @JsonProperty("polyline")
        private String polyline;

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
