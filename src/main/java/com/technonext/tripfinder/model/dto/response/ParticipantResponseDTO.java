package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.EventType;
import com.technonext.tripfinder.enam.ServiceCategory;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.Data;

import java.util.Map;

@Data
public class ParticipantResponseDTO {

    @JsonProperty("participant_id")
    private String participantId;

    private Location location;

    @JsonProperty("timestamp")
    private String timestamp;

    @JsonProperty("event")
    private String event;

    @JsonProperty("event_type")
    private EventType eventType;

    @JsonProperty("source")
    private String source;

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("service_option")
    private ServiceOption serviceOption;

    @JsonProperty("service_category")
    private ServiceCategory serviceCategory;

    @JsonProperty("location_context")
    private Map<String, Object> locationContext;

    @Data
    public static class Location {

        private double latitude;
        private double longitude;
        private String speed;
        private int direction;
        private double altitude;
        @JsonProperty("h3_index")
        private String h3Index;
    }
}
