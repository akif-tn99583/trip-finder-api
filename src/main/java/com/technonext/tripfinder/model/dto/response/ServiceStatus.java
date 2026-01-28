package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ServiceStatus {

    @JsonProperty("road_network_loaded")
    private Boolean roadNetworkLoaded;

    @JsonProperty("strategy")
    private String strategy;

    @JsonProperty("message")
    private String message;
}