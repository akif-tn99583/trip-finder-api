package com.technonext.tripfinder.model.dto.request;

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
public class PriorityEngineRequestDTO {

    @JsonProperty("participant_id")
    private String participantId;

    @JsonProperty("location")
    private Location location;

    @JsonProperty("timestamp")
    private String timestamp;

    @JsonProperty("event")
    private String event;

    @JsonProperty("event_type")
    private String eventType;

    @JsonProperty("source")
    private String source;

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("service_option")
    private ServiceOption serviceOption;

    @JsonProperty("fare")
    private BigDecimal fare;

    @JsonProperty("sub_total_fare")
    private BigDecimal subTotalFare;

    @JsonProperty("driver_to_pickup_eta")
    private String driverToPickupEta;

    @JsonProperty("pickup_to_drop_eta")
    private String pickupToDropEta;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Location {

        @JsonProperty("latitude")
        private double latitude;

        @JsonProperty("longitude")
        private double longitude;

        @JsonProperty("speed")
        private String speed;

        @JsonProperty("direction")
        private int direction;

        @JsonProperty("altitude")
        private double altitude;

        @JsonProperty("h3_index")
        private String h3Index;

    }

}

