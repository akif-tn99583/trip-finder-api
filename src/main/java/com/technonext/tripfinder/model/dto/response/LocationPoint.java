package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LocationPoint {
    private Double latitude;
    private Double longitude;
    private String event;
    private String eventType;
    private String serviceType;
    private String serviceOption;
}
