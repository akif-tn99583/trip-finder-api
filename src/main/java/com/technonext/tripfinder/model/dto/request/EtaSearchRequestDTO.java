package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LatLng;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EtaSearchRequestDTO {

    @JsonProperty("trip_search_id")
    private UUID tripSearchId;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("calculate_on_type_only")
    private Boolean calculateOnTypeOnly;

    @JsonProperty("zone_info")
    private ZoneInfoDTO zoneInfo;

    @JsonProperty("pickup")
    private LatLng pickup;

    @JsonProperty("drop")
    private LatLng drop;

    @JsonProperty("source_location")
    private LatLng sourceLocation;

    @JsonProperty("stoppages")
    private List<stoppageLatLng> stoppages;

    @JsonProperty("services")
    private List<ServiceCriteriaDTO> services;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class stoppageLatLng {

        @Schema(description = "Latitude", example = "23.789715")
        private Double latitude;

        @Schema(description = "Longitude", example = "90.414161")
        private Double longitude;

        @JsonProperty("stoppage_order")
        private Integer stoppageOrder;

    }




}
