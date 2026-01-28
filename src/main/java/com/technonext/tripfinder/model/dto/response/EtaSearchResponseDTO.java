package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EtaSearchResponseDTO {

    @JsonProperty("time_unit")
    private String timeUnit;

    @JsonProperty("distance_unit")
    private String distanceUnit;

    @JsonProperty("source_to_pickup_eta_duration")
    private String sourceToPickupEtaDuration;

    @JsonProperty("etas")
    private List<ETAs> etas;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ETAs {

        @JsonProperty("service")
        private ServiceCriteriaDTO service;

        @JsonProperty("drop_off_eta")
        private Integer dropOffEta;

        @JsonProperty("pick_up_eta")
        private Integer pickUpEta;

        @JsonProperty("drop_off_distance")
        private Double dropOffDistance;

        @JsonProperty("pick_up_distance")
        private Double pickUpDistance;

        @JsonProperty("faster")
        private Boolean faster;

        @JsonProperty("drop_off_distance_km")
        private Double dropOffDistanceKm;

        @JsonProperty("route_segments")
        private List<RouteSegmentDTO> routeSegments;
    }

}

