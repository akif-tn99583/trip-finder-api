package com.technonext.tripfinder.model.dto;

import com.technonext.tripfinder.enam.TripStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripEtaState {

    private String tripId;
    private TripStatus tripStatus;

    private double lastLat;
    private double lastLng;
    private Instant lastUpdateTime;

    private long stopDurationSeconds;

    private int currentSegmentIndex;
    private List<RouteSegment> segments;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RouteSegment {

        private Integer order; // null for final destination
        private double remainingDistance;
        private double remainingEta;

        private double endLat;
        private double endLng;

        private boolean completed;
    }
}


