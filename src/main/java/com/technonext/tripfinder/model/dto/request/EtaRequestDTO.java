package com.technonext.tripfinder.model.dto.request;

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
public class EtaRequestDTO {

    @JsonProperty("service")
    private ServiceCriteriaDTO service;

    @JsonProperty("destination")
    private Location destination;

    @JsonProperty("sources")
    private List<Location> sources;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Location {

        @JsonProperty("participant_id")
        private String participantId;

        @JsonProperty("latitude")
        private Double latitude;

        @JsonProperty("longitude")
        private Double longitude;
    }

}
