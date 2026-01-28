package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.EventType;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.model.dto.LatLng;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NearbyParticipantRequestDTOV2 {

    @JsonProperty("trip_request_id")
    private String tripRequestId;

    @JsonProperty("source")
    private String source;

    @JsonProperty("pick_up")
    private LatLng pickUp;

    @JsonProperty("drop_off")
    private LatLng dropOff;

    @JsonProperty("stoppages")
    private List<LatLng> stoppages;

//    @JsonProperty("latitude")
//    private Double latitude;
//
//    @JsonProperty("longitude")
//    private Double longitude;

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("service_option")
    private ServiceOption serviceOption;

    @JsonProperty("event_types")
    private List<EventType> eventTypes;

    @JsonProperty("max_participants")
    private Integer maxParticipants;

    @JsonProperty("max_time_seconds")
    private Integer maxTimeSeconds;

}

