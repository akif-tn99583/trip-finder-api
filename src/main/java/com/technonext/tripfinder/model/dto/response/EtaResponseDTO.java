package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EtaResponseDTO {

    @JsonProperty("pickup_etas")
    private List<PickUpEta> pickUpEtas;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class PickUpEta {

        @JsonProperty("participant_id")
        private String participantId;

        @JsonProperty("driver_distance_to_pick_up")
        private Double driverDistanceToPickUp;

        @JsonProperty("driver_time_to_pick_up")
        private Integer driverTimeToPickUp;
    }

}