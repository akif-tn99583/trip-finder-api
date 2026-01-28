package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PriorityEngineResponseDTO {

    @JsonProperty("participant_id")
    private String participantId;
    private Location location;
    private String timestamp;
    private String event;
    @JsonProperty("event_type")
    private String eventType;
    private String source;
    @JsonProperty("service_type")
    private ServiceType serviceType;
    @JsonProperty("service_option")
    private ServiceOption serviceOption;
    private BigDecimal fare;
    @JsonProperty("sub_total_fare")
    private BigDecimal subTotalFare;
    @JsonProperty("driver_to_pick_up_eta")
    private String driverToPickupEta;
    @JsonProperty("pick_up_to_drop_eta")
    private String pickupToDropEta;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Location {

        private double latitude;
        private double longitude;
        private String speed;
        private int direction;
        private double altitude;
        private String h3Index;
    }
}

