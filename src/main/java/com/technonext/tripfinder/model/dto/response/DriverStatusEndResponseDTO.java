package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.kafka.common.protocol.types.Field;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverStatusEndResponseDTO {

    @JsonProperty("time_unit")
    private String timeUnit;

    @JsonProperty("distance_unit")
    private String distanceUnit;

    @JsonProperty("ride_summary")
    private RideSummary rideSummary;

    @JsonProperty("fare")
    private FinalFareResponseDTO fare;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RideSummary {

        @JsonProperty("final_drop_off_eta")
        private Integer finalDropOffEta;

        @Column(name = "final_drop_off_distance")
        private Double finalDropOffDistance;

        @JsonProperty("pickup")
        private Location pickup;

        @JsonProperty("drop")
        private Location drop;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {

        @JsonProperty("address")
        private String address;

        @JsonProperty("geocode_name")
        private String geocodeName;

    }

}
