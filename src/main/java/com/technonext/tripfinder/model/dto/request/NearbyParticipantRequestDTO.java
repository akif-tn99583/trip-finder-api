package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.EventType;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NearbyParticipantRequestDTO {

    @JsonProperty("source")
    private String source;

    @JsonProperty("lat")
    private Double latitude;

    @JsonProperty("lng")
    private Double longitude;

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("service_option")
    private ServiceOption serviceOption;

    @JsonProperty("event_type")
    private EventType eventType;

    @JsonProperty("radius")
    private Integer radius;

}

